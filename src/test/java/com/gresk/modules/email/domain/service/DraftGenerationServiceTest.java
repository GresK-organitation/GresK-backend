package com.gresk.modules.email.domain.service;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.ClassificationSource;
import com.gresk.modules.email.domain.model.valueobject.DraftReplyStatus;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DraftGenerationServiceTest {

    private final DraftGenerationService service = new DraftGenerationService();
    private final EmailMessage email = EmailFixtures.received("Consulta", "Texto");

    @ParameterizedTest
    @EnumSource(value = EmailClassification.class, names = {"RIDER", "CACHE", "HORARIO", "CONFIRMACION"})
    void proponeRespuestaParaLosTramites(EmailClassification type) {
        EmailDraftReply draft = service.draftFor(email, result(type, null, "Recibido")).orElseThrow();

        assertThat(draft.getSubject()).isEqualTo("Re: Consulta");
        assertThat(draft.getStatus()).isEqualTo(DraftReplyStatus.PENDING_REVIEW);
    }

    @ParameterizedTest
    @EnumSource(value = EmailClassification.class, names = {"RIDER", "CACHE", "HORARIO", "CONFIRMACION"}, mode = EnumSource.Mode.EXCLUDE)
    void loDemasLoContestaUnaPersonaDigaLoQueDigaLaIa(EmailClassification type) {
        assertThat(service.draftFor(email, result(type, "Re: Pago", "Pago confirmado"))).isEmpty();
    }

    @Test
    void sinTextoNoHayBorradorYUnAsuntoLargoSeRecorta() {
        assertThat(service.draftFor(email, result(EmailClassification.RIDER, "Re", " "))).isEmpty();
        assertThat(service.draftFor(email, result(EmailClassification.RIDER, "x".repeat(700), "Vale")).orElseThrow().getSubject()).hasSize(500);
    }

    private static EmailProcessingResult result(EmailClassification type, String subject, String body) {
        return new EmailProcessingResult(EmailFixtures.by(ClassificationSource.CLAUDE, type, 0.9), List.of(), null, subject, body);
    }
}
