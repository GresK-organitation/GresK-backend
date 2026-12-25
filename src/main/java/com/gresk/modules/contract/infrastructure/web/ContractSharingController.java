package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.port.in.GenerateContractPdfUseCase;
import com.gresk.modules.contract.application.port.in.SendContractByEmailUseCase;
import com.gresk.modules.contract.application.port.in.ShareContractUseCase;
import com.gresk.modules.contract.infrastructure.web.dto.ContractResponse;
import com.gresk.modules.contract.infrastructure.web.mapper.ContractWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.share.SendByEmailRequest;
import com.gresk.shared.infrastructure.share.ShareLinkRequest;
import com.gresk.shared.infrastructure.share.ShareLinkResponse;
import com.gresk.shared.infrastructure.share.ShareTokenResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contracts/{contractId}")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Contratos")
@RequiredArgsConstructor
public class ContractSharingController {

    private final GenerateContractPdfUseCase generatePdf;
    private final ShareContractUseCase shareContract;
    private final SendContractByEmailUseCase sendByEmail;
    private final ContractWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/pdf")
    @Operation(summary = "Descargar el contrato en PDF", description = "Sin firmar, con el contenido de ahora.")
    @ApiResponse(responseCode = "200", description = "El PDF, como descarga")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable UUID contractId) {
        byte[] pdf = generatePdf.execute(contractId, security.currentUserId()).content();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"contract-" + contractId + ".pdf\"").body(pdf);
    }

    @GetMapping("/share-link")
    @Operation(summary = "Ver el enlace público", description = "Su caducidad y cuántas veces se ha abierto.")
    @ApiResponse(responseCode = "200", description = "El enlace, con el token a `null` si no se ha compartido")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ShareLinkResponse findShareLink(@PathVariable UUID contractId) {
        return ShareLinkResponse.of(shareContract.find(contractId, security.currentUserId()));
    }

    @PostMapping("/share-link")
    @Operation(summary = "Crear o renovar el enlace público",
            description = "Si había uno caducado, el token cambia. No enseña nada mientras el contrato esté en borrador.")
    @ApiResponse(responseCode = "200", description = "El token del enlace")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "La validez no está entre 0 y 365 días")
    public ShareTokenResponse openShareLink(@PathVariable UUID contractId, @Valid @RequestBody(required = false) ShareLinkRequest request) {
        Integer days = request == null ? null : request.expiresInDays();
        return new ShareTokenResponse(shareContract.open(contractId, security.currentUserId(), days).getShareToken());
    }

    @DeleteMapping("/share-link")
    @Operation(summary = "Revocar el enlace público", description = "Deja de funcionar al momento.")
    @ApiResponse(responseCode = "204", description = "Revocado, o no había ninguno")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<Void> revokeShareLink(@PathVariable UUID contractId) {
        shareContract.revoke(contractId, security.currentUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/email")
    @Operation(summary = "Enviar el contrato por correo", description = "Desde el Gmail conectado de la promotora. Un borrador pasa a enviado si el correo sale.")
    @ApiResponse(responseCode = "200", description = "El contrato, ya enviado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "La promotora no ha conectado su Gmail")
    @ApiResponse(responseCode = "422", description = "Está cancelado, no se ha elegido ni PDF ni enlace, o la validez no está entre 0 y 365 días")
    public ContractResponse sendByEmail(@PathVariable UUID contractId, @Valid @RequestBody SendByEmailRequest request) {
        return mapper.toResponse(sendByEmail.execute(contractId, security.currentUserId(), request.toDelivery()));
    }
}
