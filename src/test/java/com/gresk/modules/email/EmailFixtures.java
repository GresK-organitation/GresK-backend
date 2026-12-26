package com.gresk.modules.email;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;
import com.gresk.modules.email.domain.model.valueobject.ClassificationSource;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import com.gresk.modules.email.domain.model.valueobject.MailLabel;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Correos de ejemplo para los tests del módulo. */
public final class EmailFixtures {

    public static final PromoterId PROMOTER = PromoterId.of(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001"));
    public static final MailLabel LABEL = new MailLabel("Label_7", "Conciertos");
    public static final GmailTokens TOKENS = new GmailTokens("access", "refresh", Instant.now().plusSeconds(3600));

    private EmailFixtures() {}

    public static EmailMessage received(String subject, String body) {
        return received("thread-1", subject, body);
    }

    public static EmailMessage received(String threadId, String subject, String body) {
        return EmailMessage.receive(PROMOTER, "msg-" + UUID.randomUUID(), threadId, content(subject, body), Instant.now());
    }

    public static EmailMessage withFiles(String subject, String... filenames) {
        return EmailMessage.receive(PROMOTER, "msg-" + UUID.randomUUID(), "thread-1",
                new EmailContent("sala@example.com", "Sala Apolo", List.of("promo@example.com"), subject, "", null, Map.of(), List.of(filenames)), Instant.now());
    }

    public static EmailMessage sent(String to) {
        return EmailMessage.sent(PROMOTER, "msg-" + UUID.randomUUID(), "thread-1",
                new EmailContent("promo@example.com", null, List.of(to), "Alquiler", "Hola", null, Map.of(), List.of()), Instant.now());
    }

    public static EmailContent content(String subject, String body) {
        return new EmailContent("sala@example.com", "Sala Apolo", List.of("promo@example.com"), subject, body, null,
                Map.of("message-id", "<original@example.com>"), List.of());
    }

    public static IncomingEmail incoming(String messageId, String subject, IncomingEmail.AttachmentRef... files) {
        return new IncomingEmail(messageId, "thread-1", content(subject, "Texto"), Instant.now(), false, List.of(files));
    }

    public static ClassificationResult by(ClassificationSource source, EmailClassification classification, double confidence) {
        return new ClassificationResult(classification, confidence, source);
    }

    /** Con la etiqueta ya elegida. */
    public static GmailAccount account(Long historyId) {
        GmailAccount account = GmailAccount.connect(PROMOTER, "promo@example.com", TOKENS, historyId);
        account.readOnly(LABEL);
        return account;
    }
}
