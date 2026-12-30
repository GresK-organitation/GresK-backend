package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.port.in.ArchiveContractUseCase;
import com.gresk.modules.contract.application.port.in.CancelContractUseCase;
import com.gresk.modules.contract.application.port.in.ReopenContractUseCase;
import com.gresk.modules.contract.application.port.in.SendContractUseCase;
import com.gresk.modules.contract.application.port.in.SignContractUseCase;
import com.gresk.modules.contract.application.port.in.SignedPdfUseCase;
import com.gresk.modules.contract.infrastructure.web.dto.ContractResponse;
import com.gresk.modules.contract.infrastructure.web.dto.SignedPdfResponse;
import com.gresk.modules.contract.infrastructure.web.mapper.ContractWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/** El camino de un contrato hasta la firma, que se hace por fuera de la aplicación. */
@RestController
@RequestMapping("/api/v1/contracts/{contractId}")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Contratos")
@RequiredArgsConstructor
public class ContractSignatureController {

    private final SendContractUseCase sendContract;
    private final SignContractUseCase signContract;
    private final ArchiveContractUseCase archiveContract;
    private final CancelContractUseCase cancelContract;
    private final ReopenContractUseCase reopenContract;
    private final SignedPdfUseCase signedPdf;
    private final ContractWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/send")
    @Operation(summary = "Marcarlo como enviado", description = "Para un borrador que se ha mandado por fuera de la aplicación.")
    @ApiResponse(responseCode = "200", description = "El contrato, en `SENT`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está en borrador")
    public ContractResponse send(@PathVariable UUID contractId) {
        return mapper.toResponse(sendContract.execute(contractId, security.currentUserId()));
    }

    @PostMapping("/sign")
    @Operation(summary = "Marcarlo como firmado", description = "Si es de actuación y tiene evento, queda apuntado en la agenda.")
    @ApiResponse(responseCode = "200", description = "El contrato, en `SIGNED`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está pendiente de firma")
    public ContractResponse sign(@PathVariable UUID contractId) {
        return mapper.toResponse(signContract.execute(contractId, security.currentUserId()));
    }

    @PostMapping("/archive")
    @Operation(summary = "Archivar un contrato firmado")
    @ApiResponse(responseCode = "200", description = "El contrato, en `ARCHIVED`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está firmado")
    public ContractResponse archive(@PathVariable UUID contractId) {
        return mapper.toResponse(archiveContract.execute(contractId, security.currentUserId()));
    }

    @PostMapping("/cancel")
    @Operation(summary = "Cancelar un contrato sin firmar", description = "No se puede deshacer. Su enlace público deja de enseñarlo.")
    @ApiResponse(responseCode = "200", description = "El contrato, en `CANCELLED`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está firmado, archivado o cancelado")
    public ContractResponse cancel(@PathVariable UUID contractId) {
        return mapper.toResponse(cancelContract.execute(contractId, security.currentUserId()));
    }

    @PostMapping("/reopen")
    @Operation(summary = "Volver a borrador", description = "Para corregir un contrato enviado. Antes se guarda una versión de cómo se envió.")
    @ApiResponse(responseCode = "200", description = "El contrato, en `DRAFT`")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está pendiente de firma")
    public ContractResponse reopen(@PathVariable UUID contractId) {
        return mapper.toResponse(reopenContract.execute(contractId, security.currentUserId()));
    }

    @PostMapping(value = "/signed-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir el PDF firmado", description = "Un PDF de hasta 15 MB. Si se esperaba la firma, el contrato queda firmado; si ya había otro, lo sustituye.")
    @ApiResponse(responseCode = "200", description = "El contrato con su PDF")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No es un PDF, pesa demasiado, tiene una amenaza o el contrato aún no se ha enviado")
    @ApiResponse(responseCode = "503", description = "El antivirus no responde")
    public ContractResponse uploadSignedPdf(@PathVariable UUID contractId, @RequestParam("file") MultipartFile file) {
        return mapper.toResponse(signedPdf.upload(contractId, security.currentUserId(), FileUploads.raw(file).content()));
    }

    @GetMapping("/signed-pdf")
    @Operation(summary = "Descargar el PDF firmado", description = "El enlace vale 5 minutos.")
    @ApiResponse(responseCode = "200", description = "Dónde descargarlo")
    @ApiResponse(responseCode = "404", description = "El contrato no existe, es de otra promotora o no tiene PDF firmado")
    public SignedPdfResponse downloadSignedPdf(@PathVariable UUID contractId) {
        return new SignedPdfResponse(signedPdf.downloadUrl(contractId, security.currentUserId()));
    }
}
