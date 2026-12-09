package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.*;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReviewEmailAttachmentUseCaseTest {

    private final UUID promoter = UUID.randomUUID();
    private EmailAttachmentRepositoryPort repository;
    private EmailMessageRepositoryPort emails;
    private GetEmailAttachmentUseCase getAttachment;
    private ReviewEmailAttachmentUseCase useCase;
    private EmailMessage email;
    private EmailAttachment attachment;

    @BeforeEach
    void setUp() {
        repository = mock(EmailAttachmentRepositoryPort.class);
        emails = mock(EmailMessageRepositoryPort.class);
        getAttachment = mock(GetEmailAttachmentUseCase.class);
        useCase = new ReviewEmailAttachmentUseCase(getAttachment, repository, emails);

        email = EmailMessage.receive(PromoterId.of(promoter), "ext", "t", "a@b.com", null, List.of(),
                "Asunto", "Cuerpo", null, null, Instant.now());
        attachment = EmailAttachment.receive(EmailAttachmentId.generate(), email.getId(), PromoterId.of(promoter),
                "0.1", "scan.pdf", "application/pdf", 10, "h", "k", AttachmentKind.OTRO);
        when(getAttachment.execute(any(), any())).thenReturn(attachment);
        when(emails.findById(any())).thenReturn(Optional.of(email));
        when(repository.save(any(EmailAttachment.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void aceptarConEmailVinculadoValidaYCorrigeElTipo() {
        email.linkToShow(UUID.randomUUID(), null);

        EmailAttachment result = useCase.accept(UUID.randomUUID(), promoter, AttachmentKind.CONTRATO);

        assertEquals(AttachmentReviewStatus.ACCEPTED, result.getReviewStatus());
        assertEquals(AttachmentKind.CONTRATO, result.getKind());
        assertNotNull(result.getReviewedAt());
    }

    @Test
    void aceptarSinProduccionSeRechazaSinGuardar() {
        assertThrows(InvalidEmailStateException.class, () -> useCase.accept(UUID.randomUUID(), promoter, null));
        verify(repository, never()).save(any());
    }

    @Test
    void rechazarNoExigeProduccion() {
        assertEquals(AttachmentReviewStatus.REJECTED, useCase.reject(UUID.randomUUID(), promoter).getReviewStatus());
    }

    @Test
    void unAdjuntoBloqueadoNoSePuedeValidarNiRechazar() {
        attachment = EmailAttachment.blocked(EmailAttachmentId.generate(), email.getId(), PromoterId.of(promoter),
                "0.1", "x.pdf", "application/pdf", 10, "h", "Contenido no corresponde");
        when(getAttachment.execute(any(), any())).thenReturn(attachment);
        email.linkToShow(UUID.randomUUID(), null);

        assertThrows(InvalidEmailStateException.class, () -> useCase.accept(UUID.randomUUID(), promoter, null));
        assertThrows(InvalidEmailStateException.class, () -> useCase.reject(UUID.randomUUID(), promoter));
    }
}
