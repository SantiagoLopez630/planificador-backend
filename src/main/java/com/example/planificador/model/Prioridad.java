package com.example.planificador.model;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

public enum Prioridad {

    CRITICA("Crítica", 72, 6),
    ALTA("Alta", 48, 12),
    MEDIA("Media", 24, 24),
    BAJA("Baja", 12, 0);

    private final String etiqueta;
    private final int anticipacionHoras;
    private final int frecuenciaHoras;

    Prioridad(String etiqueta, int anticipacionHoras, int frecuenciaHoras) {
        this.etiqueta = etiqueta;
        this.anticipacionHoras = anticipacionHoras;
        this.frecuenciaHoras = frecuenciaHoras;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getAnticipacionHoras() {
        return anticipacionHoras;
    }

    public int getFrecuenciaHoras() {
        return frecuenciaHoras;
    }

    public static Optional<Prioridad> desdeEtiqueta(String texto) {
        if (texto == null) {
            return Optional.empty();
        }
        String limpio = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        for (Prioridad p : values()) {
            String candidata = Normalizer.normalize(p.etiqueta, Normalizer.Form.NFD)
                    .replaceAll("\\p{M}", "")
                    .toLowerCase(Locale.ROOT);
            if (candidata.equals(limpio)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }
}
