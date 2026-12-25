package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;
import com.gresk.modules.email.domain.model.valueobject.AttachmentReviewStatus;
import com.gresk.modules.email.domain.model.valueobject.ReceivedFile;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailAttachmentTest {

    private static final ReceivedFile FILE = new ReceivedFile("0.1", "rider.pdf", "application/pdf", 10, "abc");

    @Test
    void alAceptarloSePuedeCorregirLoQueEs() {
        EmailAttachment attachment = EmailAttachment.receive(EmailAttachmentId.generate(), EmailFixtures.received("Hola", ""), FILE, "clave", AttachmentKind.OTRO);
        attachment.accept(AttachmentKind.RIDER);
        assertThat(attachment.getKind()).isEqualTo(AttachmentKind.RIDER);
        assertThat(attachment.getReviewStatus()).isEqualTo(AttachmentReviewStatus.ACCEPTED);
        attachment.reject();
        assertThat(attachment.getReviewStatus()).isEqualTo(AttachmentReviewStatus.REJECTED);
        attachment.accept(null);
        assertThat(attachment.getKind()).isEqualTo(AttachmentKind.RIDER);
    }

    @Test
    void unoBloqueadoNoSePuedeAceptarNiAbrir() {
        EmailAttachment blocked = EmailAttachment.blocked(EmailFixtures.received("Hola", ""), FILE, "virus");
        assertThat(blocked.getStorageKey()).isEmpty();
        assertThatThrownBy(() -> blocked.accept(null)).isInstanceOf(InvalidEmailStateException.class).hasMessageContaining("virus");
        assertThatThrownBy(blocked::reject).isInstanceOf(InvalidEmailStateException.class);
        assertThatThrownBy(blocked::requireNotBlocked).isInstanceOf(InvalidEmailStateException.class);
    }
}
