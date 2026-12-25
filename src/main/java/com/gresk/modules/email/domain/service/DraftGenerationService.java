package com.gresk.modules.email.domain.service;

import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult;

import java.util.Optional;
import java.util.Set;

/**
 * Convierte la respuesta que propone la IA en un borrador. Solo para los trámites habituales: lo que habla de dinero que ya se debe, de contratos
 * o de cambios lo contesta siempre una persona, diga lo que diga la IA.
 */
public class DraftGenerationService {

    private static final Set<EmailClassification> ROUTINE = Set.of(
            EmailClassification.RIDER, EmailClassification.CACHE, EmailClassification.HORARIO, EmailClassification.CONFIRMACION);

    public Optional<EmailDraftReply> draftFor(EmailMessage email, EmailProcessingResult result) {
        EmailClassification type = result.classification().classification();
        String body = result.suggestedReplyBody();
        if (!ROUTINE.contains(type) || body == null || body.isBlank()) return Optional.empty();
        String subject = result.suggestedReplySubject();
        return Optional.of(EmailDraftReply.propose(email, type, subject == null || subject.isBlank() ? email.getContent().replySubject() : shorten(subject), body));
    }

    private static String shorten(String subject) {
        return subject.length() <= 500 ? subject : subject.substring(0, 500);
    }
}
