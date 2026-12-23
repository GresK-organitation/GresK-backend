package com.gresk.modules.contract.infrastructure.web;

import com.gresk.shared.infrastructure.share.SendByEmailRequest;
import com.gresk.shared.infrastructure.share.ShareLinkRequest;
import com.gresk.shared.infrastructure.share.ShareLinkResponse;
import com.gresk.modules.contract.application.command.CreateContractCommand;
import com.gresk.modules.contract.application.command.CreateContractFromTemplateCommand;
import com.gresk.modules.contract.application.command.UpdateContractCommand;
import com.gresk.modules.contract.application.usecase.*;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.infrastructure.web.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final CreateContractUseCase              createUseCase;
    private final CreateContractFromTemplateUseCase  fromTemplateUseCase;
    private final GetContractUseCase                 getUseCase;
    private final GetPromoterContractsUseCase        listUseCase;
    private final UpdateContractUseCase              updateUseCase;
    private final UnlinkContractEventUseCase         unlinkEventUseCase;
    private final LinkContractToShowUseCase          linkToShowUseCase;
    private final SendContractUseCase                sendUseCase;
    private final SignContractUseCase                signUseCase;
    private final ArchiveContractUseCase             archiveUseCase;
    private final CancelContractUseCase              cancelUseCase;
    private final ReopenContractUseCase              reopenUseCase;
    private final SendContractByEmailUseCase         sendByEmailUseCase;
    private final CloneContractUseCase               cloneUseCase;
    private final GenerateContractPdfUseCase         pdfUseCase;
    private final UploadSignedPdfUseCase             uploadPdfUseCase;
    private final GenerateShareLinkUseCase           shareLinkUseCase;
    private final GetContractStatsUseCase            statsUseCase;
    private final ContractResponseMapper             mapper;

    // ── POST /api/v1/contracts ────────────────────────────────────────────────
    @PostMapping
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> create(
            @RequestBody @Valid CreateContractRequest request,
            @AuthenticationPrincipal String promoterId) {

        var contract = createUseCase.execute(new CreateContractCommand(
                promoterId, request.type(),
                request.partyAName(), request.partyATaxId(), request.partyAAddress(),
                request.partyASignatoryName(), request.partyASignatoryRole(), request.partyAEmail(),
                request.partyACountry(), request.partyATaxResident()));

        return ResponseEntity
                .created(URI.create("/api/v1/contracts/" + contract.getId()))
                .body(mapper.toResponse(contract));
    }

    // ── POST /api/v1/contracts/from-template ─────────────────────────────────
    @PostMapping("/from-template")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> createFromTemplate(
            @RequestBody @Valid CreateContractFromTemplateRequest request,
            @AuthenticationPrincipal String promoterId) {

        var contract = fromTemplateUseCase.execute(new CreateContractFromTemplateCommand(
                promoterId, request.type(),
                request.partyAName(), request.partyATaxId(), request.partyAAddress(),
                request.partyASignatoryName(), request.partyASignatoryRole(), request.partyAEmail(),
                request.linkedEventId(), request.linkedArtistId(),
                request.partyACountry(), request.partyATaxResident()));

        return ResponseEntity
                .created(URI.create("/api/v1/contracts/" + contract.getId()))
                .body(mapper.toResponse(contract));
    }

    // ── GET /api/v1/contracts ─────────────────────────────────────────────────
    @GetMapping
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<List<ContractSummaryResponse>> list(
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(required = false) ContractType   type,
            @AuthenticationPrincipal String promoterId) {

        List<ContractSummaryResponse> result = listUseCase.execute(promoterId, status, type)
                .stream().map(mapper::toSummary).toList();
        return ResponseEntity.ok(result);
    }

    // ── GET /api/v1/contracts/stats ───────────────────────────────────────────
    @GetMapping("/stats")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractStatsResponse> stats(@AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toStatsResponse(statsUseCase.execute(promoterId)));
    }

    // ── GET /api/v1/contracts/{id} ────────────────────────────────────────────
    @GetMapping("/{contractId}")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> getById(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(getUseCase.execute(contractId, promoterId)));
    }

    // ── PUT /api/v1/contracts/{id} ────────────────────────────────────────────
    // Reemplaza el contenido editable: un campo vacío se borra. Excepciones, que se conservan si no
    // se envían: partyA, partyB, clauses y linkedEventId (se desvincula con DELETE .../linked-event).
    @PutMapping("/{contractId}")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> update(
            @PathVariable String contractId,
            @RequestBody UpdateContractRequest request,
            @AuthenticationPrincipal String promoterId) {

        UpdateContractCommand cmd = buildUpdateCommand(contractId, promoterId, request);
        return ResponseEntity.ok(mapper.toResponse(updateUseCase.execute(cmd)));
    }

    // ── PUT /api/v1/contracts/{id}/link ───────────────────────────────────────
    @PutMapping("/{contractId}/link")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> link(
            @PathVariable String contractId,
            @RequestBody LinkContractRequest request,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(linkToShowUseCase.execute(
                contractId, promoterId, request.showId(), Boolean.TRUE.equals(request.general()))));
    }

    // ── DELETE /api/v1/contracts/{id}/linked-event ────────────────────────────
    @DeleteMapping("/{contractId}/linked-event")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> unlinkEvent(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(unlinkEventUseCase.execute(contractId, promoterId)));
    }

    // ── POST /api/v1/contracts/{id}/send ──────────────────────────────────────
    @PostMapping("/{contractId}/send")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> send(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(sendUseCase.execute(contractId, promoterId)));
    }

    // ── POST /api/v1/contracts/{id}/sign ──────────────────────────────────────
    @PostMapping("/{contractId}/sign")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> sign(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(signUseCase.execute(contractId, promoterId)));
    }

    // ── POST /api/v1/contracts/{id}/archive ───────────────────────────────────
    @PostMapping("/{contractId}/archive")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> archive(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(archiveUseCase.execute(contractId, promoterId)));
    }

    // ── POST /api/v1/contracts/{id}/cancel ────────────────────────────────────
    @PostMapping("/{contractId}/cancel")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> cancel(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(cancelUseCase.execute(contractId, promoterId)));
    }

    // ── POST /api/v1/contracts/{id}/email ─────────────────────────────────────
    @PostMapping("/{contractId}/email")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> sendByEmail(
            @PathVariable String contractId,
            @RequestBody @Valid SendByEmailRequest request,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(sendByEmailUseCase.execute(contractId, promoterId, request.toDelivery())));
    }

    // ── POST /api/v1/contracts/{id}/reopen ────────────────────────────────────
    @PostMapping("/{contractId}/reopen")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> reopen(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(reopenUseCase.execute(contractId, promoterId)));
    }

    // ── POST /api/v1/contracts/{id}/clone ─────────────────────────────────────
    @PostMapping("/{contractId}/clone")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> clone(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {

        var cloned = cloneUseCase.execute(contractId, promoterId);
        return ResponseEntity
                .created(URI.create("/api/v1/contracts/" + cloned.getId()))
                .body(mapper.toResponse(cloned));
    }

    // ── GET /api/v1/contracts/{id}/pdf ────────────────────────────────────────
    @GetMapping("/{contractId}/pdf")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<byte[]> downloadPdf(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {

        byte[] pdf = pdfUseCase.execute(contractId, promoterId);
        String filename = "contract-" + contractId + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // ── POST /api/v1/contracts/{id}/signed-pdf ────────────────────────────────
    @PostMapping(value = "/{contractId}/signed-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse> uploadSignedPdf(
            @PathVariable String contractId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal String promoterId) throws java.io.IOException {

        return ResponseEntity.ok(mapper.toResponse(
                uploadPdfUseCase.execute(contractId, promoterId, file.getBytes())));
    }

    // ── GET /api/v1/contracts/{id}/signed-pdf ─────────────────────────────────
    @GetMapping("/{contractId}/signed-pdf")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<Map<String, String>> signedPdf(
            @PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(Map.of("url", uploadPdfUseCase.downloadUrl(contractId, promoterId)));
    }

    // ── Enlace público: ver, crear o renovar, y revocar ──────────────────────
    @GetMapping("/{contractId}/share-link")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ShareLinkResponse> shareInfo(@PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(ShareLinkResponse.of(shareLinkUseCase.info(contractId, promoterId)));
    }

    @PostMapping("/{contractId}/share-link")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<Map<String, String>> generateShareLink(
            @PathVariable String contractId,
            @RequestBody(required = false) @Valid ShareLinkRequest body,
            @AuthenticationPrincipal String promoterId) {

        String token = shareLinkUseCase.execute(contractId, promoterId, body != null ? body.expiresInDays() : null);
        return ResponseEntity.ok(Map.of("shareToken", token));
    }

    @DeleteMapping("/{contractId}/share-link")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<Void> revokeShareLink(@PathVariable String contractId,
            @AuthenticationPrincipal String promoterId) {
        shareLinkUseCase.revoke(contractId, promoterId);
        return ResponseEntity.noContent().build();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private UpdateContractCommand buildUpdateCommand(String contractId, String promoterId,
                                                      UpdateContractRequest r) {
        List<UpdateContractCommand.PaymentTermData> terms = r.paymentTerms() == null ? null :
                r.paymentTerms().stream()
                        .map(p -> new UpdateContractCommand.PaymentTermData(
                                p.percentage(), p.description(), p.method(), p.paid()))
                        .toList();

        List<UpdateContractCommand.ClauseData> clauses = r.clauses() == null ? null :
                r.clauses().stream()
                        .map(c -> new UpdateContractCommand.ClauseData(c.order(), c.title(), c.content()))
                        .toList();

        UpdateContractCommand.WithholdingTaxData wht = r.withholdingTax() == null ? null :
                new UpdateContractCommand.WithholdingTaxData(
                        r.withholdingTax().type(), r.withholdingTax().ratePercentage(),
                        r.withholdingTax().taxBase(), r.withholdingTax().withheldAmount(),
                        r.withholdingTax().exemptionReason());

        return new UpdateContractCommand(
                contractId, promoterId,
                toPartyData(r.partyA()), toPartyData(r.partyB()),
                r.perfVenue(), r.perfEventDate(), r.perfDurationMinutes(), r.perfShowTime(),
                r.feeAmount(), r.feeCurrency(), terms, wht,
                clauses,
                r.jurisdiction(), r.contractCity(), r.contractDate(),
                r.linkedEventId(), r.linkedArtistId(), r.linkedRiderId(), r.layout()
        );
    }

    private UpdateContractCommand.PartyData toPartyData(ContractPartyRequest p) {
        return p == null ? null : new UpdateContractCommand.PartyData(p.name(), p.taxId(), p.address(),
                p.signatoryName(), p.signatoryRole(), p.email(), p.country(), p.taxResident());
    }
}
