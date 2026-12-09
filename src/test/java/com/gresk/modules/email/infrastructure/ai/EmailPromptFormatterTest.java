package com.gresk.modules.email.infrastructure.ai;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmailPromptFormatterTest {

    private EmailMessage email(String body) {
        return EmailMessage.receive(PromoterId.of(UUID.randomUUID()), "m", "t", "marina@costa.demo", "Marina Costa",
                List.of(), "Liquidación", body, null, null, Instant.now());
    }

    @Test
    void incluyeLosNombresDeLosAdjuntosComoPista() {
        EmailMessage email = email("");
        email.declareAttachmentNames(List.of("liquidacion.xlsx", "ticket_bar.pdf"));

        String prompt = EmailPromptFormatter.format(email);

        assertTrue(prompt.contains("Adjuntos: liquidacion.xlsx, ticket_bar.pdf"));
        assertTrue(prompt.contains("Asunto: Liquidación"));
    }

    @Test
    void sinAdjuntosNoAñadeLaLinea() {
        assertFalse(EmailPromptFormatter.format(email("Hola")).contains("Adjuntos:"));
    }
}
