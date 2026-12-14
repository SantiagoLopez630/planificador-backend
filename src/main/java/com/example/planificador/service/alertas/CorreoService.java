package com.example.planificador.service.alertas;

import com.example.planificador.config.AppProperties;
import com.example.planificador.exception.ServicioNoDisponibleException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CorreoService {

    private final ObjectProvider<JavaMailSender> mailSender;
    private final AppProperties props;

    @Value("${spring.mail.username:}")
    private String usuarioSmtp;

    public boolean estaConfigurado() {
        return mailSender.getIfAvailable() != null;
    }

    public void enviarHtml(String para, String asunto, String html) throws MessagingException {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            throw new ServicioNoDisponibleException(
                    "El correo no está configurado en el servidor (define SPRING_MAIL_HOST, SPRING_MAIL_USERNAME y SPRING_MAIL_PASSWORD).");
        }
        MimeMessage mensaje = sender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, false, "UTF-8");
        helper.setTo(para);
        helper.setSubject(asunto);
        helper.setText(html, true);

        String remitente = props.getAlertas().getRemitente();
        if (remitente != null && !remitente.isBlank()) {
            helper.setFrom(remitente);
        } else if (usuarioSmtp != null && !usuarioSmtp.isBlank()) {
            helper.setFrom(usuarioSmtp);
        }
        sender.send(mensaje);
    }
}
