package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.application.port.in.GenerateRiderPdfUseCase;
import com.gresk.modules.rider.application.port.in.SendRiderByEmailUseCase;
import com.gresk.modules.rider.application.port.in.ShareRiderUseCase;
import com.gresk.modules.rider.infrastructure.web.dto.ShareTokenResponse;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.share.SendByEmailRequest;
import com.gresk.shared.infrastructure.share.ShareLinkRequest;
import com.gresk.shared.infrastructure.share.ShareLinkResponse;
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
@RequestMapping("/api/v1/riders/{riderId}")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Riders")
@RequiredArgsConstructor
public class RiderSharingController {

    private final GenerateRiderPdfUseCase generatePdf;
    private final ShareRiderUseCase shareRider;
    private final SendRiderByEmailUseCase sendByEmail;
    private final SecurityContextService security;

    @GetMapping("/pdf")
    @Operation(summary = "Descargar el rider en PDF")
    @ApiResponse(responseCode = "200", description = "El PDF, como descarga")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable UUID riderId) {
        byte[] pdf = generatePdf.execute(riderId, security.currentUserId()).content();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"rider-" + riderId + ".pdf\"").body(pdf);
    }

    @GetMapping("/share-link")
    @Operation(summary = "Ver el enlace público", description = "Su caducidad y cuántas veces se ha abierto.")
    @ApiResponse(responseCode = "200", description = "El enlace, con el token a `null` si no se ha compartido")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ShareLinkResponse findShareLink(@PathVariable UUID riderId) {
        return ShareLinkResponse.of(shareRider.find(riderId, security.currentUserId()));
    }

    @PostMapping("/share-link")
    @Operation(summary = "Crear o renovar el enlace público", description = "Si había uno caducado, el token cambia.")
    @ApiResponse(responseCode = "200", description = "El token del enlace")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "La validez no está entre 0 y 365 días")
    public ShareTokenResponse openShareLink(@PathVariable UUID riderId, @Valid @RequestBody(required = false) ShareLinkRequest request) {
        Integer days = request == null ? null : request.expiresInDays();
        return new ShareTokenResponse(shareRider.open(riderId, security.currentUserId(), days).getShareToken());
    }

    @DeleteMapping("/share-link")
    @Operation(summary = "Revocar el enlace público", description = "Deja de funcionar al momento.")
    @ApiResponse(responseCode = "204", description = "Revocado, o no había ninguno")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<Void> revokeShareLink(@PathVariable UUID riderId) {
        shareRider.revoke(riderId, security.currentUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/email")
    @Operation(summary = "Enviar el rider por correo", description = "Desde el Gmail conectado de la promotora.")
    @ApiResponse(responseCode = "204", description = "Enviado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "La promotora no ha conectado su Gmail")
    @ApiResponse(responseCode = "422", description = "No se ha elegido ni PDF ni enlace, o la validez no está entre 0 y 365 días")
    public ResponseEntity<Void> sendByEmail(@PathVariable UUID riderId, @Valid @RequestBody SendByEmailRequest request) {
        sendByEmail.execute(riderId, security.currentUserId(), request.toDelivery());
        return ResponseEntity.noContent().build();
    }
}
