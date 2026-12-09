package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.command.StoreAttachmentCommand;
import com.gresk.modules.email.domain.model.AttachmentKind;
import com.gresk.modules.email.domain.model.AttachmentReviewStatus;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.email.application.service.AttachmentScreeningService;
import com.gresk.modules.email.domain.exception.ScannerUnavailableException;
import com.gresk.modules.email.domain.port.out.MalwareScannerPort;
import com.gresk.modules.email.domain.service.AttachmentClassifier;
import com.gresk.modules.email.domain.service.ContentSniffer;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.port.out.FileStoragePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class StoreEmailAttachmentUseCaseTest {

    private EmailMessageRepositoryPort emails;
    private EmailAttachmentRepositoryPort attachments;
    private FileStoragePort storage;
    private MalwareScannerPort scanner;
    private StoreEmailAttachmentUseCase useCase;
    private EmailMessage email;

    @BeforeEach
    void setUp() {
        emails = mock(EmailMessageRepositoryPort.class);
        attachments = mock(EmailAttachmentRepositoryPort.class);
        storage = mock(FileStoragePort.class);
        scanner = mock(MalwareScannerPort.class);
        when(scanner.scan(any())).thenReturn(MalwareScannerPort.ScanResult.ok());
        AttachmentPolicy policy = new AttachmentPolicy();
        useCase = new StoreEmailAttachmentUseCase(emails, attachments, storage, policy, new AttachmentClassifier(),
                new AttachmentScreeningService(policy, new ContentSniffer(), scanner));
        email = EmailMessage.receive(PromoterId.of(UUID.randomUUID()), "ext", "t", "marina@costa.demo", "Marina",
                List.of(), "Liquidación Rock en la Rambla", "Adjunto liquidación", null, null, Instant.now());
        when(emails.findById(any())).thenReturn(Optional.of(email));
        when(attachments.save(any(EmailAttachment.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private StoreAttachmentCommand cmd(String filename, byte[] content) {
        return new StoreAttachmentCommand(email.getId().value(), "0.1", filename, "application/pdf", content);
    }

    @Test
    void guardaElFicheroEnAlmacenamientoYRegistraLosMetadatosPendientesDeValidar() {
        Optional<EmailAttachment> saved = useCase.execute(cmd("scan0001.pdf", "%PDF-1.4 contenido".getBytes()));

        assertTrue(saved.isPresent());
        EmailAttachment a = saved.get();
        assertEquals(AttachmentReviewStatus.PENDING_REVIEW, a.getReviewStatus());
        assertEquals(AttachmentKind.LIQUIDACION, a.getKind()); // por el asunto del email
        assertEquals(64, a.getSha256().length());
        assertEquals(18, a.getSizeBytes());
        verify(storage).put(eq(a.getStorageKey()), any(), eq("application/pdf"));
    }

    @Test
    void unFormatoNoPermitidoSeRegistraComoBloqueadoSinGuardarElFichero() {
        EmailAttachment a = useCase.execute(cmd("virus.exe", "MZ....".getBytes())).orElseThrow();

        assertEquals(AttachmentReviewStatus.BLOCKED, a.getReviewStatus());
        assertEquals("", a.getStorageKey());
        assertTrue(a.getBlockReason().contains("no permitido"));
        verifyNoInteractions(storage);
        verifyNoInteractions(scanner);
    }

    @Test
    void unPdfFalsoSeBloqueaPorqueElContenidoNoCorresponde() {
        EmailAttachment a = useCase.execute(cmd("factura.pdf", "<html>hola</html>".getBytes())).orElseThrow();

        assertEquals(AttachmentReviewStatus.BLOCKED, a.getReviewStatus());
        assertTrue(a.getBlockReason().contains("no corresponde"));
        verifyNoInteractions(storage);
    }

    @Test
    void siElAntivirusDetectaAmenazaSeBloqueaConLaFirma() {
        when(scanner.scan(any())).thenReturn(MalwareScannerPort.ScanResult.infected("Eicar-Test-Signature"));

        EmailAttachment a = useCase.execute(cmd("rider.pdf", "%PDF-1.4 x".getBytes())).orElseThrow();

        assertEquals(AttachmentReviewStatus.BLOCKED, a.getReviewStatus());
        assertTrue(a.getBlockReason().contains("Eicar-Test-Signature"));
        verifyNoInteractions(storage);
    }

    @Test
    void sinVeredictoDelAntivirusNoSeGuardaNiSeRegistraNada() {
        when(scanner.scan(any())).thenThrow(new ScannerUnavailableException("caído", null));

        assertThrows(ScannerUnavailableException.class, () -> useCase.execute(cmd("a.pdf", "%PDF-x".getBytes())));
        verifyNoInteractions(storage);
        verify(attachments, never()).save(any());
    }

    @Test
    void unAdjuntoEnviadoPorLaPromotoraQuedaValidadoYSinReescanear() {
        EmailAttachment a = useCase.storeSent(cmd("propuesta.pdf", "%PDF-1.4 p".getBytes())).orElseThrow();

        assertEquals(AttachmentReviewStatus.ACCEPTED, a.getReviewStatus());
        verifyNoInteractions(scanner);
        verify(storage).put(any(), any(), any());
    }

    @Test
    void elMismoContenidoNoSeDuplicaAunqueCambieLaParteMime() {
        when(attachments.existsByEmailIdAndSha256(any(), any())).thenReturn(true);

        assertTrue(useCase.execute(cmd("a.pdf", "%PDF-x".getBytes())).isEmpty());
        verifyNoInteractions(storage);
    }

    @Test
    void sincronizarDosVecesNoDuplica() {
        when(attachments.existsByEmailIdAndPartId(any(), eq("0.1"))).thenReturn(true);

        assertTrue(useCase.execute(cmd("a.pdf", "%PDF-x".getBytes())).isEmpty());
        verifyNoInteractions(storage);
    }

    @Test
    void siFallaElRegistroSeBorraElObjetoHuerfano() {
        when(attachments.save(any(EmailAttachment.class))).thenThrow(new IllegalStateException("db"));

        assertThrows(IllegalStateException.class, () -> useCase.execute(cmd("a.pdf", "%PDF-x".getBytes())));
        verify(storage).delete(anyString());
    }
}
