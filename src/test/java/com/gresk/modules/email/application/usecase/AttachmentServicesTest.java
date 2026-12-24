package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.exception.EmailAttachmentNotFoundException;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;
import com.gresk.modules.email.domain.model.valueobject.AttachmentReviewStatus;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.port.out.FileStoragePort;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class AttachmentServicesTest {

    private static final UUID PROMOTER = EmailFixtures.PROMOTER.value();
    private static final byte[] PDF = "%PDF-1.7 contenido".getBytes();

    private final InMemoryEmail module = new InMemoryEmail();
    private final EmailMessage email = module.emails.save(EmailFixtures.received("Liquidación", ""));
    private final ReviewEmailAttachmentService review = new ReviewEmailAttachmentService(module.ownedAttachments, module.ownedEmails, module.attachments);

    @Test
    void seGuardaUnaVezAunqueLlegueDosVecesOEnOtroSitio() {
        store("0.1", "scan.pdf", PDF);
        store("0.1", "scan.pdf", PDF);
        store("0.2", "otro.pdf", PDF);

        assertThat(module.attachments.only().getKind()).isEqualTo(AttachmentKind.LIQUIDACION);
        assertThat(module.files).hasSize(1);
    }

    @Test
    void loQueNoSeAdmiteNoSeGuardaPeroConsta() {
        store("0.1", "programa.exe", PDF);
        store("0.2", "vacio.pdf", new byte[0]);
        store("0.3", "falso.pdf", "<html>".getBytes());

        assertThat(module.attachments.all.values()).hasSize(3).allMatch(EmailAttachment::isBlocked);
        assertThat(module.files).isEmpty();
        UUID blocked = module.attachments.all.values().iterator().next().getId().value();
        assertThatThrownBy(() -> downloads().execute(blocked, PROMOTER)).isInstanceOf(InvalidEmailStateException.class);
    }

    @Test
    void siNoSePuedeApuntarNoQuedaElFicheroSuelto() {
        module.attachments.broken = true;
        assertThatThrownBy(() -> store("0.1", "scan.pdf", PDF)).isInstanceOf(IllegalStateException.class);
        assertThat(module.files).isEmpty();
    }

    @Test
    void soloSeAceptaSiElCorreoEstaEnUnaProduccion() {
        store("0.1", "scan.pdf", PDF);
        UUID id = module.attachments.only().getId().value();
        assertThatThrownBy(() -> review.accept(id, PROMOTER, null)).isInstanceOf(InvalidEmailStateException.class);
        assertThatThrownBy(() -> review.reject(id, UUID.randomUUID())).isInstanceOf(EmailAttachmentNotFoundException.class);

        email.assignTo(EmailLink.toShow(UUID.randomUUID(), null));
        assertThat(review.accept(id, PROMOTER, AttachmentKind.FACTURA).getKind()).isEqualTo(AttachmentKind.FACTURA);
        assertThat(review.reject(id, PROMOTER).getReviewStatus()).isEqualTo(AttachmentReviewStatus.REJECTED);
    }

    private GetAttachmentDownloadUrlService downloads() {
        return new GetAttachmentDownloadUrlService(module.ownedAttachments, module.attachments, mock(FileStoragePort.class));
    }

    private void store(String partId, String filename, byte[] content) {
        module.attachmentStore.storeReceived(email, partId, new FileUpload(filename, "application/pdf", content));
    }
}
