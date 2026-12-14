package com.example.planificador.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UtilidadesTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 12);

    @Test
    void rachaPrimerAcceso() {
        assertEquals(new RachaCalculator.Resultado(1, true), RachaCalculator.registrarAcceso(null, HOY, 0));
    }

    @Test
    void rachaMismoDiaNoCambia() {
        assertEquals(new RachaCalculator.Resultado(5, false), RachaCalculator.registrarAcceso(HOY, HOY, 5));
    }

    @Test
    void rachaDiaSiguienteSuma() {
        assertEquals(new RachaCalculator.Resultado(6, true), RachaCalculator.registrarAcceso(HOY.minusDays(1), HOY, 5));
    }

    @Test
    void rachaSeRompeSiSeSaltaUnDia() {
        assertEquals(new RachaCalculator.Resultado(1, true), RachaCalculator.registrarAcceso(HOY.minusDays(2), HOY, 9));
    }

    @Test
    void rachaNoSeRompeConRelojAtrasado() {
        assertEquals(new RachaCalculator.Resultado(4, false), RachaCalculator.registrarAcceso(HOY.plusDays(1), HOY, 4));
    }

    @Test
    void semanaDesdeLunesOdomingo() {
        assertEquals(LocalDate.of(2026, 12, 7), SemanaUtil.inicioSemana(HOY, SemanaUtil.primerDia("Lunes")));
        assertEquals(LocalDate.of(2026, 12, 6), SemanaUtil.inicioSemana(HOY, SemanaUtil.primerDia("Domingo")));
        assertEquals(LocalDate.of(2026, 12, 7), SemanaUtil.inicioSemana(LocalDate.of(2026, 12, 7), SemanaUtil.primerDia(null)));
        assertEquals(LocalDate.of(2026, 12, 13), SemanaUtil.finSemana(LocalDate.of(2026, 12, 7)));
    }

    @Test
    void formatoHoraMinuto() {
        assertEquals("113:44", TiempoUtil.formatearHHMM(113 * 3600 + 44 * 60 + 30));
        assertEquals("00:16", TiempoUtil.formatearHHMM(960));
        assertEquals("00:00", TiempoUtil.formatearHHMM(-5));
    }
}
