package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.api.MailAttachment;
import com.gresk.modules.email.api.event.ThreadActivityEvent;
import com.gresk.modules.email.application.command.ApproveDraftReplyCommand;
import com.gresk.modules.email.application.command.ReplyToEmailCommand;
import com.gresk.modules.email.domain.exception.AttachmentRejectedException;
import com.gresk.modules.email.domain.exception.DraftReplyNotFoundException;
import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.modules.email.domain.exception.EmailSendFailedException;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.exception.InvalidDraftReplyStatusException;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.AttachmentReviewStatus;
import com.gresk.modules.email.domain.model.valueobject.DraftReplyStatus;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail;
import com.gresk.modules.email.domain.port.out.MalwareScannerPort;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OutgoingRepliesTest {

    private static final UUID PROMOTER = EmailFixtures.PROMOTER.value();
    private static final byte[] PDF = "%PDF-1.7 contenido".getBytes();

    private final InMemoryEmail module = new InMemoryEmail();
    private final ReplyToEmailService reply = new ReplyToEmailService(module.ownedEmails, module.replies);
    private final ApproveDraftReplyService approve = new ApproveDraftReplyService(module.ownedEmails, module.replies);
    private final EmailMessage original = module.emails.save(EmailFixtures.received("Alquiler", "¿Os va bien?"));

    @BeforeEach
    void connected() {
        module.accounts.save(EmailFixtures.account(1L));
    }

    @Test
    void laRespuestaSaleEnElHiloYQuedaGuardadaConSuVinculoYSusFicheros() {
        original.assignTo(EmailLink.toShow(UUID.randomUUID(), null));

        EmailMessage sent = reply.execute(command(null, "Perfecto", new FileUpload("contrato.pdf", "application/pdf", PDF)));

        OutgoingEmail email = sentEmail();
        assertThat(email.to()).isEqualTo("sala@example.com");
        assertThat(email.subject()).isEqualTo("Re: Alquiler");
        assertThat(email.threadId()).isEqualTo("thread-1");
        assertThat(email.inReplyToMessageId()).isEqualTo("<original@example.com>");
        assertThat(sent.isOutbound()).isTrue();
        assertThat(sent.getLink()).isEqualTo(original.getLink());
        assertThat(sent.getContent().fromAddress()).isEqualTo("promo@example.com");
        assertThat(module.attachments.only().getReviewStatus()).isEqualTo(AttachmentReviewStatus.ACCEPTED);
        assertThat(module.published).containsExactly(new ThreadActivityEvent(PROMOTER, "thread-1"));
    }

    @Test
    void siLaSincronizacionYaLoHabiaTraidoNoSeDuplica() {
        EmailMessage synced = module.emails.save(EmailMessage.sent(EmailFixtures.PROMOTER, "sent-1", "thread-1", EmailFixtures.content("Re", ""), Instant.now()));
        assertThat(reply.execute(command("Asunto", "Perfecto"))).isSameAs(synced);
        assertThat(module.emails.all).hasSize(2);
    }

    @Test
    void nadaSaleSiElMensajeOUnFicheroNoValen() {
        assertThatThrownBy(() -> reply.execute(command(null, " "))).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> reply.execute(command(null, "Hola", new FileUpload("virus.exe", null, PDF)))).isInstanceOf(AttachmentRejectedException.class);
        assertThatThrownBy(() -> reply.execute(command(null, "Hola", new FileUpload("falso.pdf", null, "<html>".getBytes()))))
                .isInstanceOf(AttachmentRejectedException.class).hasMessageContaining("falso.pdf");
        FileUpload file = new FileUpload("a.pdf", null, PDF);
        assertThatThrownBy(() -> reply.execute(command(null, "Hola", Collections.nCopies(11, file).toArray(FileUpload[]::new))))
                .isInstanceOf(AttachmentRejectedException.class);
        FileUpload big = new FileUpload("a.pdf", null, Arrays.copyOf(PDF, 11 * 1024 * 1024));
        assertThatThrownBy(() -> reply.execute(command(null, "Hola", big, big))).isInstanceOf(AttachmentRejectedException.class);
        when(module.antivirus.scan(any())).thenReturn(MalwareScannerPort.ScanResult.infected("Eicar"));
        assertThatThrownBy(() -> reply.execute(command(null, "Hola", file))).hasMessageContaining("Eicar");
        verifyNoInteractions(module.gmail);
    }

    @Test
    void sinGmailOConOtraPromotoraNoSePuede() {
        assertThatThrownBy(() -> reply.execute(new ReplyToEmailCommand(original.getId().value(), UUID.randomUUID(), null, "Hola", List.of())))
                .isInstanceOf(EmailMessageNotFoundException.class);
        module.accounts.delete(EmailFixtures.PROMOTER);
        assertThatThrownBy(() -> reply.execute(command(null, "Hola"))).isInstanceOf(GmailNotConnectedException.class);
    }

    @Test
    void unaVezEnviadoNoPoderGuardarElFicheroNoEsUnFalloDelEnvio() {
        module.attachments.broken = true;
        assertThat(reply.execute(command(null, "Hola", new FileUpload("a.pdf", null, PDF))).isOutbound()).isTrue();
        assertThat(module.files).isEmpty();
    }

    @Test
    void unBorradorAprobadoSeEnviaUnaSolaVez() {
        EmailDraftReply draft = draft();

        assertThat(approve.execute(new ApproveDraftReplyCommand(draft.getId().value(), PROMOTER, "Con cambios")).getStatus()).isEqualTo(DraftReplyStatus.SENT);
        assertThat(sentEmail().body()).isEqualTo("Con cambios");
        assertThatThrownBy(() -> approve.execute(new ApproveDraftReplyCommand(draft.getId().value(), PROMOTER, null)))
                .isInstanceOf(InvalidDraftReplyStatusException.class);
        verify(module.gmail, times(1)).send(any(), any(), any());
    }

    @Test
    void siGmailNoLoEnviaElBorradorVuelveARevision() {
        EmailDraftReply draft = draft();
        when(module.gmail.send(any(), any(), any())).thenThrow(new EmailSendFailedException("no contesta"));

        assertThatThrownBy(() -> approve.execute(new ApproveDraftReplyCommand(draft.getId().value(), PROMOTER, null))).isInstanceOf(EmailSendFailedException.class);
        assertThat(draft.getStatus()).isEqualTo(DraftReplyStatus.PENDING_REVIEW);
    }

    @Test
    void soloSuPromotoraVeCambiaYDescartaUnBorrador() {
        UUID id = draft().getId().value();
        assertThat(new GetDraftService(module.ownedEmails).execute(id, PROMOTER).originalEmail()).isSameAs(original);
        assertThat(new EditDraftService(module.ownedEmails).execute(id, PROMOTER, "Otro").getEditedBody()).isEqualTo("Otro");
        DiscardDraftService discard = new DiscardDraftService(module.ownedEmails);
        assertThatThrownBy(() -> discard.execute(id, UUID.randomUUID())).isInstanceOf(DraftReplyNotFoundException.class);
        discard.execute(id, PROMOTER);
        assertThat(module.drafts.all.values()).singleElement().extracting(EmailDraftReply::getStatus).isEqualTo(DraftReplyStatus.DISCARDED);
    }

    @Test
    void otrosModulosEnvianDesdeElMismoGmail() {
        module.promoterMailbox.send(PROMOTER, "manager@example.com", "Contrato", "Hola", List.of(new MailAttachment("c.pdf", "application/pdf", PDF)));
        assertThat(sentEmail().attachments()).singleElement().extracting(FileUpload::filename).isEqualTo("c.pdf");
        assertThat(sentEmail().threadId()).isNull();
    }

    private EmailDraftReply draft() {
        return module.drafts.save(EmailDraftReply.propose(original, EmailClassification.CACHE, "Re: Alquiler", "Vale"));
    }

    private OutgoingEmail sentEmail() {
        ArgumentCaptor<OutgoingEmail> sent = ArgumentCaptor.forClass(OutgoingEmail.class);
        verify(module.gmail).send(any(), eq("promo@example.com"), sent.capture());
        return sent.getValue();
    }

    private ReplyToEmailCommand command(String subject, String body, FileUpload... files) {
        return new ReplyToEmailCommand(original.getId().value(), PROMOTER, subject, body, List.of(files));
    }
}
