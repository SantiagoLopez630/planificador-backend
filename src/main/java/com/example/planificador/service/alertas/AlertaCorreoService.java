package com.example.planificador.service.alertas;

import com.example.planificador.config.AppProperties;
import com.example.planificador.model.Prioridad;
import com.example.planificador.model.Tarea;
import com.example.planificador.model.Usuario;
import com.example.planificador.repository.TareaRepository;
import com.example.planificador.service.UsuarioService;
import com.example.planificador.service.alertas.PoliticaAlertas.Decision;
import com.example.planificador.service.alertas.PoliticaAlertas.TipoAlerta;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertaCorreoService {

    private final TareaRepository tareas;
    private final CorreoService correo;
    private final AppProperties props;

    private record Aviso(Tarea tarea, Decision decision) {
    }

    public int procesarAlertas() {
        return procesarAlertas(Instant.now());
    }

    public int procesarAlertas(Instant ahora) {
        if (!correo.estaConfigurado()) {
            log.warn("Alertas omitidas: no hay SMTP configurado (SPRING_MAIL_HOST).");
            return 0;
        }

        AppProperties.Alertas cfg = props.getAlertas();
        PoliticaAlertas politica = new PoliticaAlertas(
                cfg.getDiasMaximosVencida(), cfg.getSilencioDesde(), cfg.getSilencioHasta());

        LocalDate hoyUtc = LocalDate.ofInstant(ahora, ZoneOffset.UTC);
        LocalDate desde = hoyUtc.minusDays(cfg.getDiasMaximosVencida() + 2L);
        LocalDate hasta = hoyUtc.plusDays(5);

        Map<Long, List<Aviso>> porUsuario = new LinkedHashMap<>();
        for (Tarea t : tareas.candidatasAAlertar(desde, hasta)) {
            Usuario u = t.getUsuario();
            Prioridad prioridad = Prioridad.desdeEtiqueta(t.getPrioridad()).orElse(Prioridad.MEDIA);
            ZoneId zona = UsuarioService.zonaDe(u);
            Decision d = politica.evaluar(prioridad, t.getFechaLimite(), t.getUltimaAlertaEn(), ahora, zona);
            if (d.enviar()) {
                porUsuario.computeIfAbsent(u.getId(), k -> new ArrayList<>()).add(new Aviso(t, d));
            }
        }

        int enviados = 0;
        for (List<Aviso> avisos : porUsuario.values()) {
            Usuario u = avisos.get(0).tarea().getUsuario();
            try {
                correo.enviarHtml(u.getEmail(), asunto(avisos), cuerpoHtml(u, avisos));
                tareas.marcarAlertadas(avisos.stream().map(a -> a.tarea().getId()).toList(), ahora);
                enviados++;
                log.info("Alerta enviada a usuario {} ({} tarea/s)", u.getId(), avisos.size());
            } catch (Exception e) {
                log.error("No se pudo enviar la alerta al usuario {}: {}", u.getId(), e.getMessage());
            }
        }
        return enviados;
    }

    public void enviarCorreoDePrueba(Usuario u) throws jakarta.mail.MessagingException {
        String html = plantilla("Correo de prueba",
                "<p>¡Hola " + HtmlUtils.htmlEscape(u.getNombre()) + "! Si lees esto, las alertas por correo funcionan. "
                        + "Te avisaremos cuando tus tareas estén por vencer.</p>");
        correo.enviarHtml(u.getEmail(), "✅ Alertas del Planificador activas", html);
    }

    private String asunto(List<Aviso> avisos) {
        long vencidas = avisos.stream().filter(a -> a.decision().tipo() == TipoAlerta.VENCIDA).count();
        if (vencidas > 0) {
            return "⚠️ " + vencidas + (vencidas == 1 ? " tarea vencida" : " tareas vencidas")
                    + (avisos.size() > vencidas ? " y otras por vencer" : "");
        }
        return "⏰ " + avisos.size() + (avisos.size() == 1 ? " tarea por vencer" : " tareas por vencer");
    }

    private String cuerpoHtml(Usuario u, List<Aviso> avisos) {
        StringBuilder filas = new StringBuilder();
        for (Aviso a : avisos) {
            Tarea t = a.tarea();
            boolean vencida = a.decision().tipo() == TipoAlerta.VENCIDA;
            long h = Math.abs(a.decision().horasParaVencer());
            String cuando = vencida
                    ? "venció hace " + tiempoLegible(h)
                    : "vence en " + tiempoLegible(h);
            String color = vencida ? "#c0392b" : "#b9770e";
            filas.append("<tr>")
                    .append("<td style=\"padding:10px 8px;border-bottom:1px solid #eee\">")
                    .append("<strong>").append(HtmlUtils.htmlEscape(t.getNombre())).append("</strong><br>")
                    .append("<span style=\"color:#777;font-size:12px\">")
                    .append(HtmlUtils.htmlEscape(t.getCategoria())).append(" · prioridad ")
                    .append(HtmlUtils.htmlEscape(t.getPrioridad())).append(" · límite ")
                    .append(t.getFechaLimite()).append("</span></td>")
                    .append("<td style=\"padding:10px 8px;border-bottom:1px solid #eee;text-align:right;color:")
                    .append(color).append(";font-weight:bold;white-space:nowrap\">")
                    .append(cuando).append("</td></tr>");
        }
        String contenido = "<p>Hola " + HtmlUtils.htmlEscape(u.getNombre()) + ", estas tareas necesitan tu atención:</p>"
                + "<table style=\"width:100%;border-collapse:collapse\">" + filas + "</table>"
                + "<p style=\"margin-top:20px\"><a href=\"" + HtmlUtils.htmlEscape(props.getAlertas().getUrlApp())
                + "\" style=\"background:#68b0ab;color:#fff;padding:10px 18px;border-radius:6px;text-decoration:none\">"
                + "Abrir el planificador</a></p>"
                + "<p style=\"color:#999;font-size:12px\">Puedes desactivar estos avisos en Opciones → Cuenta y alertas.</p>";
        return plantilla("Tus tareas", contenido);
    }

    private static String tiempoLegible(long horas) {
        if (horas < 1) {
            return "menos de 1 hora";
        }
        if (horas < 48) {
            return horas + (horas == 1 ? " hora" : " horas");
        }
        long dias = horas / 24;
        return dias + " días";
    }

    private static String plantilla(String titulo, String contenido) {
        return "<div style=\"font-family:Arial,Helvetica,sans-serif;max-width:560px;margin:auto;color:#333\">"
                + "<h2 style=\"color:#38858a\">🏀 " + titulo + "</h2>" + contenido + "</div>";
    }
}
