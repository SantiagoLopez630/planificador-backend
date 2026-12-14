package com.example.planificador.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public final class SemanaUtil {

    private SemanaUtil() {
    }

    public static DayOfWeek primerDia(String etiqueta) {
        return etiqueta != null && etiqueta.trim().equalsIgnoreCase("domingo")
                ? DayOfWeek.SUNDAY
                : DayOfWeek.MONDAY;
    }

    public static LocalDate inicioSemana(LocalDate fecha, DayOfWeek primerDia) {
        return fecha.with(TemporalAdjusters.previousOrSame(primerDia));
    }

    public static LocalDate finSemana(LocalDate inicio) {
        return inicio.plusDays(6);
    }
}
