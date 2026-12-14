package com.example.planificador.service.alertas;

import com.example.planificador.model.Prioridad;
import com.example.planificador.service.alertas.PoliticaAlertas.Decision;
import com.example.planificador.service.alertas.PoliticaAlertas.TipoAlerta;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PoliticaAlertasTest {

    private static final ZoneId BOG = ZoneId.of("America/Bogota");
    private static final LocalDate VENCE = LocalDate.of(2026, 12, 15);
    private final PoliticaAlertas politica = new PoliticaAlertas(3, 22, 7);

    private static Instant en(String iso) {
        return LocalDateTime.parse(iso).atZone(BOG).toInstant();
    }

    private boolean avisa(Prioridad p, Instant ultima, String ahora) {
        return politica.evaluar(p, VENCE, ultima, en(ahora), BOG).enviar();
    }

    @Test
    void criticaEmpieza72HorasAntesYRepiteCada6Horas() {
        assertFalse(avisa(Prioridad.CRITICA, null, "2026-12-12T12:00"), "4 días antes: todavía no");
        assertTrue(avisa(Prioridad.CRITICA, null, "2026-12-13T08:00"), "entra en la ventana: primer aviso");
        Instant ultima = en("2026-12-13T08:00");
        assertFalse(avisa(Prioridad.CRITICA, ultima, "2026-12-13T11:00"), "3 h después: no");
        assertFalse(avisa(Prioridad.CRITICA, ultima, "2026-12-13T13:30"), "5 h 30: no");
        assertTrue(avisa(Prioridad.CRITICA, ultima, "2026-12-13T13:56"), "dentro de la tolerancia de 5 min");
        assertTrue(avisa(Prioridad.CRITICA, ultima, "2026-12-13T14:00"), "6 h: sí");
    }

    @Test
    void altaEmpieza48HorasAntesYRepiteCada12Horas() {
        assertFalse(avisa(Prioridad.ALTA, null, "2026-12-13T23:00"));
        assertTrue(avisa(Prioridad.ALTA, null, "2026-12-14T09:00"));
        assertFalse(avisa(Prioridad.ALTA, en("2026-12-14T09:00"), "2026-12-14T15:00"));
        assertTrue(avisa(Prioridad.ALTA, en("2026-12-14T09:00"), "2026-12-14T21:00"));
    }

    @Test
    void mediaEmpieza24HorasAntesYRepiteCada24Horas() {
        assertFalse(avisa(Prioridad.MEDIA, null, "2026-12-14T20:00"));
        assertTrue(avisa(Prioridad.MEDIA, null, "2026-12-15T08:00"));
        assertFalse(avisa(Prioridad.MEDIA, en("2026-12-15T08:00"), "2026-12-15T20:00"));
    }

    @Test
    void bajaAvisaUnaSolaVezPorFase() {
        assertFalse(avisa(Prioridad.BAJA, null, "2026-12-15T11:00"));
        Decision porVencer = politica.evaluar(Prioridad.BAJA, VENCE, null, en("2026-12-15T13:00"), BOG);
        assertTrue(porVencer.enviar());
        assertEquals(TipoAlerta.POR_VENCER, porVencer.tipo());
        assertFalse(avisa(Prioridad.BAJA, en("2026-12-15T13:00"), "2026-12-15T21:00"), "no repite por vencer");

        Decision vencida = politica.evaluar(Prioridad.BAJA, VENCE, en("2026-12-15T13:00"), en("2026-12-16T08:00"), BOG);
        assertTrue(vencida.enviar());
        assertEquals(TipoAlerta.VENCIDA, vencida.tipo());
        assertFalse(avisa(Prioridad.BAJA, en("2026-12-16T08:00"), "2026-12-17T08:00"), "no repite vencida");
    }

    @Test
    void alPasarAVencidaSeAvisaEnseguida() {
        Decision d = politica.evaluar(Prioridad.MEDIA, VENCE, en("2026-12-15T20:00"), en("2026-12-16T08:00"), BOG);
        assertTrue(d.enviar());
        assertEquals(TipoAlerta.VENCIDA, d.tipo());
    }

    @Test
    void dejaDeInsistirTrasLosDiasMaximosDeVencida() {
        assertTrue(avisa(Prioridad.CRITICA, en("2026-12-17T08:00"), "2026-12-18T10:00"));
        assertFalse(avisa(Prioridad.CRITICA, en("2026-12-18T10:00"), "2026-12-20T10:00"));
    }

    @Test
    void respetaElHorarioSilencioso() {
        assertFalse(avisa(Prioridad.CRITICA, null, "2026-12-14T23:30"));
        assertFalse(avisa(Prioridad.CRITICA, null, "2026-12-14T03:00"));
        assertTrue(avisa(Prioridad.CRITICA, null, "2026-12-14T07:00"));
        assertTrue(avisa(Prioridad.CRITICA, null, "2026-12-14T21:59"));
        assertTrue(new PoliticaAlertas(3, 22, 22).evaluar(Prioridad.CRITICA, VENCE, null, en("2026-12-14T03:00"), BOG).enviar(),
                "silencio desactivado");
    }

    @Test
    void usaLaZonaHorariaDelUsuarioParaElVencimiento() {
        Decision d = new PoliticaAlertas(3, 0, 0).evaluar(Prioridad.MEDIA, VENCE, null, en("2026-12-15T23:30"), BOG);
        assertTrue(d.enviar());
        assertEquals(TipoAlerta.POR_VENCER, d.tipo());
    }

    @Test
    void reconoceLasEtiquetasDePrioridad() {
        assertEquals(Prioridad.CRITICA, Prioridad.desdeEtiqueta("Crítica").orElseThrow());
        assertEquals(Prioridad.CRITICA, Prioridad.desdeEtiqueta(" CRITICA ").orElseThrow());
        assertTrue(Prioridad.desdeEtiqueta("Urgente").isEmpty());
        assertTrue(Prioridad.desdeEtiqueta(null).isEmpty());
    }
}
