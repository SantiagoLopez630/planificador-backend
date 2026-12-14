package com.example.planificador.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final Alertas alertas = new Alertas();

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long expiracionMinutos = 720;
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class Alertas {
        private boolean habilitado = true;
        private String cron = "0 */15 * * * *";
        private String remitente = "";
        private String urlApp = "http://localhost:5500";
        private int diasMaximosVencida = 3;
        private int silencioDesde = 22;
        private int silencioHasta = 7;
    }
}
