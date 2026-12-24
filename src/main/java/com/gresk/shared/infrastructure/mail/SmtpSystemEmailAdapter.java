package com.gresk.shared.infrastructure.mail;

import com.gresk.shared.domain.port.out.SystemEmailPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** Envío de avisos del sistema vía SMTP (configuración spring.mail). */
@Slf4j
@Component
@RequiredArgsConstructor
public class SmtpSystemEmailAdapter implements SystemEmailPort {

    private final JavaMailSender mailSender;

    @Override
    public void send(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
        log.info("System email sent");
    }
}
