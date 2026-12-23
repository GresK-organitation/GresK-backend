package com.gresk.modules.agenda.infrastructure.adapter.mail;

import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.modules.agenda.domain.port.out.ReminderMailPort;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class SmtpReminderMailAdapter implements ReminderMailPort {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(RecurrenceRule.ZONE);

    private final JavaMailSender mailSender;

    @Override
    public void send(AgendaEntry entry, String email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("⏰ Recordatorio: " + entry.getDetails().title().replaceAll("\\R", " "));
        message.setText(body(entry));
        mailSender.send(message);
    }

    private static String body(AgendaEntry entry) {
        StringBuilder body = new StringBuilder("Tienes un recordatorio próximo:\n\n📌 ").append(entry.getDetails().title())
                .append("\nTipo: ").append(typeName(entry.getType()))
                .append("\nFecha: ").append(DATE.format(entry.getDetails().startAt())).append('\n');
        String description = entry.getDetails().description();
        if (description != null && !description.isBlank()) body.append("Descripción: ").append(description).append('\n');
        return body.append("\n— GresK").toString();
    }

    private static String typeName(EntryType type) {
        return switch (type) {
            case TASK -> "Tarea";
            case APPOINTMENT -> "Cita";
            case REMINDER -> "Recordatorio";
        };
    }
}
