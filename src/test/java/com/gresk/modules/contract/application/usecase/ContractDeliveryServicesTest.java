package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.contract.application.dto.ContractWithLook;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.exception.InvalidSignedPdfException;
import com.gresk.modules.contract.domain.exception.SignedPdfNotFoundException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.Contracts;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.model.valueobject.LogoPosition;
import com.gresk.modules.contract.domain.port.out.ContractPdfRendererPort;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.modules.email.api.AttachmentScreeningApi;
import com.gresk.modules.email.api.PromoterMailboxApi;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.FileStoragePort;
import com.gresk.shared.domain.share.DocumentDelivery;
import com.gresk.shared.domain.share.InMemoryShareLinks;
import com.gresk.shared.domain.share.ShareLinks;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Lo que sale de la aplicación: PDF, enlace público, correo y PDF firmado. */
class ContractDeliveryServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();
    private static final byte[] PDF = {'%', 'P', 'D', 'F'};
    private static final DocumentDelivery DELIVERY = new DocumentDelivery("sur@example.com", "Contrato", "Hola", true, true, 7);

    private final InMemoryContracts contracts = new InMemoryContracts();
    private final InMemoryTrail trail = new InMemoryTrail();
    private final InMemoryCompanies companies = new InMemoryCompanies();
    private final ArtistApi artists = mock(ArtistApi.class);
    private final ContractPdfRendererPort renderer = mock(ContractPdfRendererPort.class);
    private final PromoterMailboxApi mailbox = mock(PromoterMailboxApi.class);
    private final AttachmentScreeningApi screening = mock(AttachmentScreeningApi.class);
    private final FileStoragePort storage = mock(FileStoragePort.class);

    private final ContractHistory history = new ContractHistory(trail);
    private final OwnedContracts owned = new OwnedContracts(contracts);
    private final ContractLooks looks = new ContractLooks(companies, artists);
    private final ShareLinks shareLinks = new ShareLinks(new InMemoryShareLinks());
    private final ShareContractService share = new ShareContractService(owned, shareLinks, history);
    private final SendContractService send = new SendContractService(owned, history);
    private final SignContractService sign = new SignContractService(owned, history, event -> {});
    private final GenerateContractPdfService pdf = new GenerateContractPdfService(owned, looks, renderer);
    private final SendContractByEmailService email = new SendContractByEmailService(new GetContractService(owned), share, pdf,
            new ContractDeliveries(owned, send, history), mailbox, "https://gresk.test");
    private final SignedPdfService signedPdf = new SignedPdfService(owned, new SignedPdfAttacher(owned, contracts, sign, history), screening, storage);
    private final GetPublicContractService open = new GetPublicContractService(contracts, looks, shareLinks);

    private final Logo logo = Logo.create(PromoterId.of(PROMOTER), new byte[]{1}, "image/png");
    private final Contract contract = contracts.save(Contracts.draft(PROMOTER, Contracts.terms(), ContractLinks.none().with(ARTIST, null)));
    private final UUID id = contract.getId().value();

    ContractDeliveryServicesTest() {
        companies.save(logo);
        contract.design(ContractLayout.branded(CompanyBranding.none().withLogo(logo.id())));
        when(artists.find(ARTIST)).thenReturn(Optional.of(new ArtistView(ARTIST, "Banda", null)));
        when(renderer.render(any(), any(), any())).thenReturn(PDF);
        when(screening.findProblem(any(), any())).thenReturn(Optional.empty());
    }

    @Test
    void elPdf_llevaElArtistaYElLogo_salvoQueSeOculte() {
        assertThat(pdf.execute(id, PROMOTER).content()).isEqualTo(PDF);
        verify(renderer).render(contract, "Banda", logo);
        contract.design(new ContractLayout(null, null, null, logo.id(), LogoPosition.NONE, null, null, true));
        pdf.execute(id, PROMOTER);
        verify(renderer).render(contract, "Banda", null);
        contract.design(null);
        contract.link(ContractLinks.none());
        pdf.execute(id, PROMOTER);
        verify(renderer).render(contract, null, null);
    }

    @Test
    void elEnlacePublico_soloEnsenaLoQueSePuedeEnsenar() {
        String token = share.open(id, PROMOTER, null).getShareToken();
        assertThatThrownBy(() -> open.execute(token)).as("borrador").isInstanceOf(ContractNotFoundException.class);
        send.execute(id, PROMOTER);
        assertThat(open.execute(token)).isEqualTo(new ContractWithLook(contract, "Banda", logo));
        assertThat(share.find(id, PROMOTER).viewCount()).isEqualTo(1);
        assertThatThrownBy(() -> open.execute("otro")).isInstanceOf(ContractNotFoundException.class);

        share.open(id, PROMOTER, 7);
        share.revoke(id, PROMOTER);
        share.revoke(id, PROMOTER);
        assertThatThrownBy(() -> open.execute(token)).isInstanceOf(ContractNotFoundException.class);
        assertThat(trail.actions(contract)).as("renovar el mismo enlace no se anota, ni revocar dos veces")
                .containsExactly(AuditAction.SHARE_LINK_GENERATED, AuditAction.MARKED_SENT, AuditAction.SHARE_LINK_REVOKED);
        assertThatThrownBy(() -> share.open(id, OTHER, null)).isInstanceOf(ContractNotFoundException.class);
        assertThatThrownBy(() -> pdf.execute(id, OTHER)).isInstanceOf(ContractNotFoundException.class);
    }

    @Test
    void elCorreo_llevaElPdfYElEnlace_yDejaElContratoEnviado() {
        assertThat(email.execute(id, PROMOTER, DELIVERY).getStatus()).isEqualTo(ContractStatus.SENT);
        verify(mailbox).send(eq(PROMOTER), eq("sur@example.com"), eq("Contrato"),
                eq("Hola\n\nPuedes ver el contrato aquí: https://gresk.test/contracts/public/" + contract.getShareToken()),
                argThat(files -> files.size() == 1 && files.getFirst().filename().equals("contrato-GRK-2026-001.pdf")));

        email.execute(id, PROMOTER, new DocumentDelivery("sur@example.com", "Otra vez", "Hola", false, true, null));
        verify(mailbox).send(eq(PROMOTER), any(), eq("Otra vez"), any(), eq(List.of()));
        email.execute(id, PROMOTER, new DocumentDelivery("sur@example.com", "Solo PDF", "Hola", true, false, null));
        verify(mailbox).send(eq(PROMOTER), any(), eq("Solo PDF"), eq("Hola"), any());
        assertThat(trail.actions(contract)).containsExactly(AuditAction.SHARE_LINK_GENERATED, AuditAction.MARKED_SENT, AuditAction.SENT_BY_EMAIL,
                AuditAction.SENT_BY_EMAIL, AuditAction.SENT_BY_EMAIL);
    }

    @Test
    void siElCorreoNoSale_sigueEnBorrador_yUnoCanceladoNoSeEnvia() {
        doThrow(new IllegalStateException("Gmail")).when(mailbox).send(any(), any(), any(), any(), any());
        assertThatThrownBy(() -> email.execute(id, PROMOTER, DELIVERY)).hasMessage("Gmail");
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.DRAFT);
        assertThat(trail.actions(contract)).doesNotContain(AuditAction.SENT_BY_EMAIL);
        reset(mailbox);
        contract.cancel();
        assertThatThrownBy(() -> email.execute(id, PROMOTER, DELIVERY)).isInstanceOf(InvalidContractStatusTransitionException.class);
        verifyNoInteractions(mailbox);
    }

    @Test
    void elPdfFirmado_firmaElContratoYSustituyeAlAnterior() {
        assertThatThrownBy(() -> signedPdf.upload(id, PROMOTER, PDF)).as("borrador").isInstanceOf(InvalidContractStatusTransitionException.class);
        send.execute(id, PROMOTER);
        assertThatThrownBy(() -> signedPdf.downloadUrl(id, PROMOTER)).isInstanceOf(SignedPdfNotFoundException.class);
        assertThatThrownBy(() -> signedPdf.upload(id, OTHER, PDF)).isInstanceOf(ContractNotFoundException.class);

        assertThat(signedPdf.upload(id, PROMOTER, PDF).getStatus()).isEqualTo(ContractStatus.SIGNED);
        String first = contract.getSignedPdfKey();
        verify(storage).put(first, PDF, "application/pdf");
        verify(storage, never()).delete(any());
        doThrow(new IllegalStateException("S3")).when(storage).delete(first);
        signedPdf.upload(id, PROMOTER, PDF);
        verify(storage).delete(first);
        assertThat(contract.getSignedPdfKey()).isNotEqualTo(first);
        assertThat(trail.actions(contract)).containsExactly(AuditAction.MARKED_SENT, AuditAction.SIGNED, AuditAction.SIGNED_PDF_UPLOADED, AuditAction.SIGNED_PDF_UPLOADED);

        when(storage.signedDownloadUrl(contract.getSignedPdfKey(), "GRK-2026-001-firmado.pdf", Duration.ofMinutes(5)))
                .thenReturn(new FileStoragePort.SignedUrl("https://s3.test/x", Instant.now()));
        assertThat(signedPdf.downloadUrl(id, PROMOTER)).isEqualTo("https://s3.test/x");
    }

    @Test
    void unPdfQueNoVale_noSeGuarda_yUnoQueNoSeApuntaSeBorra() {
        contract.send();
        assertThatThrownBy(() -> signedPdf.upload(id, PROMOTER, new byte[15 * 1024 * 1024 + 1])).isInstanceOf(InvalidSignedPdfException.class);
        when(screening.findProblem("contrato-firmado.pdf", PDF)).thenReturn(Optional.of("Tiene un virus."));
        assertThatThrownBy(() -> signedPdf.upload(id, PROMOTER, PDF)).isInstanceOf(InvalidSignedPdfException.class).hasMessage("Tiene un virus.");
        verifyNoInteractions(storage);

        when(screening.findProblem(any(), any())).thenReturn(Optional.empty());
        SignedPdfAttacher failing = mock(SignedPdfAttacher.class);
        when(failing.attach(any(), any(), any())).thenThrow(new IllegalStateException("conflicto"));
        assertThatThrownBy(() -> new SignedPdfService(owned, failing, screening, storage).upload(id, PROMOTER, PDF)).hasMessage("conflicto");
        verify(storage).delete(argThat(key -> key.startsWith("signed-contracts/")));
    }
}
