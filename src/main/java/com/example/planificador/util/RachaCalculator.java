package com.example.planificador.util;

import java.time.LocalDate;

public final class RachaCalculator {

    private RachaCalculator() {
    }

    public record Resultado(int rachaDias, boolean esDiaNuevo) {
    }

    public static Resultado registrarAcceso(LocalDate ultimoDia, LocalDate hoy, int rachaActual) {
        if (ultimoDia == null) {
            return new Resultado(1, true);
        }
        if (hoy.equals(ultimoDia)) {
            return new Resultado(Math.max(1, rachaActual), false);
        }
        if (hoy.isBefore(ultimoDia)) {
            return new Resultado(Math.max(1, rachaActual), false);
        }
        if (ultimoDia.plusDays(1).equals(hoy)) {
            return new Resultado(Math.max(1, rachaActual) + 1, true);
        }
        return new Resultado(1, true);
    }
}
