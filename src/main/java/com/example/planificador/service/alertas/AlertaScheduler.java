package com.example.planificador.service.alertas;

import com.example.planificador.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertaScheduler {

    private final AlertaCorreoService alertas;
    private final AppProperties props;

    @Scheduled(cron = "${app.alertas.cron:0 */15 * * * *}")
    public void revisarAlertas() {
        if (!props.getAlertas().isHabilitado()) {
            return;
        }
        try {
            int enviados = alertas.procesarAlertas();
            if (enviados > 0) {
                log.info("Revisión de alertas: {} correo(s) enviado(s)", enviados);
            }
        } catch (Exception e) {
            log.error("Fallo en la revisión de alertas", e);
        }
    }
}
