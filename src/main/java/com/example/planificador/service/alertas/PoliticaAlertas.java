package com.example.planificador.service.alertas;

import com.example.planificador.model.Prioridad;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class PoliticaAlertas {

    public enum TipoAlerta { POR_VENCER, VENCIDA }

    public record Decision(boolean enviar, TipoAlerta tipo, long horasParaVencer, String motivo) {
        static Decision no(String motivo) {
            return new Decision(false, null, 0, motivo);
        }

        static Decision si(TipoAlerta tipo, long horas, String motivo) {
            return new Decision(true, tipo, horas, motivo);
        }
    }

    private static final Duration TOLERANCIA = Duration.ofMinutes(5);

    private final int diasMaximosVencida;
    private final int silencioDesdeHora;
    private final int silencioHastaHora;

    public PoliticaAlertas(int diasMaximosVencida, int silencioDesdeHora, int silencioHastaHora) {
        this.diasMaximosVencida = Math.max(0, diasMaximosVencida);
        this.silencioDesdeHora = silencioDesdeHora;
        this.silencioHastaHora = silencioHastaHora;
    }

    public static Instant momentoDeVencimiento(LocalDate fechaLimite, ZoneId zona) {
        return fechaLimite.plusDays(1).atStartOfDay(zona).toInstant();
    }

    public Decision evaluar(Prioridad prioridad, LocalDate fechaLimite, Instant ultimaAlerta,
                            Instant ahora, ZoneId zona) {

        Instant vence = momentoDeVencimiento(fechaLimite, zona);
        Instant inicioAvisos = vence.minus(Duration.ofHours(prioridad.getAnticipacionHoras()));
        Instant finAvisos = vence.plus(Duration.ofDays(diasMaximosVencida));

        if (ahora.isBefore(inicioAvisos)) {
            return Decision.no("todavía falta para empezar a avisar");
        }
        if (ahora.isAfter(finAvisos)) {
            return Decision.no("lleva demasiado tiempo vencida, se deja de insistir");
        }

        boolean vencida = !ahora.isBefore(vence);
        TipoAlerta tipo = vencida ? TipoAlerta.VENCIDA : TipoAlerta.POR_VENCER;
        long horas = Duration.between(ahora, vence).toHours();

        if (enHorarioSilencioso(ahora, zona)) {
            return Decision.no("horario silencioso");
        }

        if (ultimaAlerta == null) {
            return Decision.si(tipo, horas, "primer aviso");
        }

        if (vencida && ultimaAlerta.isBefore(vence)) {
            return Decision.si(tipo, horas, "ahora está vencida");
        }

        int frecuencia = prioridad.getFrecuenciaHoras();
        if (frecuencia == 0) {
            return Decision.no("esta prioridad avisa una sola vez por fase");
        }

        Instant proximo = ultimaAlerta.plus(Duration.ofHours(frecuencia)).minus(TOLERANCIA);
        if (ahora.isBefore(proximo)) {
            return Decision.no("ya se avisó hace poco");
        }
        return Decision.si(tipo, horas, "repetición cada " + frecuencia + " h");
    }

    public boolean enHorarioSilencioso(Instant ahora, ZoneId zona) {
        if (silencioDesdeHora == silencioHastaHora) {
            return false;
        }
        int h = ZonedDateTime.ofInstant(ahora, zona).getHour();
        if (silencioDesdeHora < silencioHastaHora) {
            return h >= silencioDesdeHora && h < silencioHastaHora;
        }
        return h >= silencioDesdeHora || h < silencioHastaHora;
    }
}
