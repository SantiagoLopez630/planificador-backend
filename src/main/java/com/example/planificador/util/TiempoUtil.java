package com.example.planificador.util;

public final class TiempoUtil {

    private TiempoUtil() {
    }

    public static String formatearHHMM(long segundos) {
        long s = Math.max(0, segundos);
        long horas = s / 3600;
        long minutos = (s % 3600) / 60;
        return String.format("%02d:%02d", horas, minutos);
    }
}
