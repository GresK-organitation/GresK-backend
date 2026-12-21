package com.gresk.modules.email.application.usecase;

import com.gresk.shared.domain.exception.ValidationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.application.service.AttachmentScreeningService;
import com.gresk.modules.email.domain.exception.AttachmentRejectedException;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.port.out.MalwareScannerPort;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.modules.email.domain.service.ContentSniffer;
import com.gresk.modules.email.domain.model.EmailDirection;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.OutgoingEmail;
import com.gresk.modules.email.domain.port.out.EmailSenderPort.SentEmail;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.LinkStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReplyToEmailUseCaseTest {

    private final UUID promoter = UUID.randomUUID();
    private final UUID showId   = UUID.randomUUID();

    private EmailMessageRepositoryPort repository;
    private GetEmailDetailUseCase      getEmailDetail;
    private EmailSenderPort            sender;
    private StoreEmailAttachmentUseCase   storeAttachment;
    private MalwareScannerPort            scanner;
    private ReplyToEmailUseCase        useCase;
    private EmailMessage               original;

    @BeforeEach
    void setUp() {
        repository     = mock(EmailMessageRepositoryPort.class);
        getEmailDetail = mock(GetEmailDetailUseCase.class);
        sender         = mock(EmailSenderPort.class);
        storeAttachment = mock(StoreEmailAttachmentUseCase.class);
        scanner = mock(MalwareScannerPort.class);
        when(scanner.scan(any())).thenReturn(MalwareScannerPort.ScanResult.ok());
        useCase = new ReplyToEmailUseCase(repository, getEmailDetail, sender, new ObjectMapper(),
                new AttachmentScreeningService(new AttachmentPolicy(), new ContentSniffer(), scanner), storeAttachment,
                mock(org.springframework.context.ApplicationEventPublisher.class));

        original = EmailMessage.receive(PromoterId.of(promoter), "ext-1", "thread-1",
                "marina@costa.demo", "Marina Costa", List.of("me@gmail.com"),
                "Liquidación Rock en la Rambla", "Adjunto liquidación", null,
                "{\"message-id\":\"<abc@mail>\",\"references\":\"<root@mail>\"}", Instant.now());
        original.linkToShow(showId, null);

        when(getEmailDetail.execute(any(), any())).thenReturn(original);
        when(repository.save(any(EmailMessage.class))).thenAnswer(inv -> inv.getArgument(0));
        when(sender.send(any())).thenReturn(new SentEmail("gm-2", "thread-1", "me@gmail.com", "<new@mail>"));
    }

    @Test
    void respondeAlRemitenteEnElMismoHiloConLasCabecerasDeRespuesta() {
        useCase.execute(UUID.randomUUID(), promoter, null, "Recibido, gracias");

        ArgumentCaptor<OutgoingEmail> sent = ArgumentCaptor.forClass(OutgoingEmail.class);
        verify(sender).send(sent.capture());
        assertEquals("marina@costa.demo", sent.getValue().to());
        assertEquals("Re: Liquidación Rock en la Rambla", sent.getValue().subject());
        assertEquals("thread-1", sent.getValue().threadId());
        assertEquals("<abc@mail>", sent.getValue().inReplyToMessageId());
        assertEquals("<root@mail>", sent.getValue().references());
    }

    @Test
    void elMensajeEnviadoSeGuardaSalienteYConElVinculoDelOriginal() {
        EmailMessage saved = useCase.execute(UUID.randomUUID(), promoter, "Asunto propio", "Hola");

        assertEquals(EmailDirection.OUTBOUND, saved.getDirection());
        assertEquals("gm-2", saved.getExternalMessageId());
        assertEquals("Asunto propio", saved.getSubject());
        assertEquals(LinkStatus.LINKED, saved.getLinkStatus());
        assertEquals(showId, saved.getShowId());
        assertTrue(saved.isProcessed());
    }

    @Test
    void siGmailFallaNoSeGuardaNada() {
        when(sender.send(any())).thenThrow(new GmailNotConnectedException("sin gmail"));

        assertThrows(GmailNotConnectedException.class,
                () -> useCase.execute(UUID.randomUUID(), promoter, null, "Hola"));
        verify(repository, never()).save(any());
    }

    @Test
    void unMensajeVacioSeRechazaSinEnviar() {
        assertThrows(ValidationException.class,
                () -> useCase.execute(UUID.randomUUID(), promoter, null, "   "));
        verifyNoInteractions(sender);
    }

    @Test
    void siLaSincronizacionYaTrajoElMensajeNoSeDuplica() {
        EmailMessage existing = EmailMessage.sent(PromoterId.of(promoter), "gm-2", "thread-1",
                "me@gmail.com", null, List.of("marina@costa.demo"), "Re", "Hola", null, null, Instant.now());
        when(repository.existsByExternalMessageId("gm-2")).thenReturn(true);
        when(repository.findByExternalMessageId("gm-2")).thenReturn(java.util.Optional.of(existing));

        assertSame(existing, useCase.execute(UUID.randomUUID(), promoter, null, "Hola"));
        verify(repository, never()).save(any());
    }

    @Test
    void conAdjuntosLosEnviaYLosGuardaEnLaProduccion() {
        var file = new ReplyToEmailUseCase.ReplyFile("propuesta.pdf", "application/pdf", "%PDF-1.4 p".getBytes());

        EmailMessage saved = useCase.execute(UUID.randomUUID(), promoter, null, "Adjunto propuesta", List.of(file));

        ArgumentCaptor<OutgoingEmail> sent = ArgumentCaptor.forClass(OutgoingEmail.class);
        verify(sender).send(sent.capture());
        assertEquals(1, sent.getValue().attachments().size());
        assertEquals("propuesta.pdf", sent.getValue().attachments().get(0).filename());
        verify(storeAttachment).storeSent(argThat(c -> c.emailId().equals(saved.getId().value()) && c.partId().equals("out-0")));
    }

    @Test
    void unAdjuntoPeligrosoAbortaElEnvioCompleto() {
        var exe = new ReplyToEmailUseCase.ReplyFile("setup.exe", "application/octet-stream", "MZ".getBytes());

        assertThrows(AttachmentRejectedException.class,
                () -> useCase.execute(UUID.randomUUID(), promoter, null, "Hola", List.of(exe)));
        verifyNoInteractions(sender);
        verify(repository, never()).save(any());
    }

    @Test
    void demasiadosArchivosSeRechazan() {
        var f = new ReplyToEmailUseCase.ReplyFile("a.pdf", "application/pdf", "%PDF-x".getBytes());
        var many = java.util.Collections.nCopies(ReplyToEmailUseCase.MAX_FILES + 1, f);

        assertThrows(AttachmentRejectedException.class,
                () -> useCase.execute(UUID.randomUUID(), promoter, null, "Hola", many));
        verifyNoInteractions(sender);
    }
}
