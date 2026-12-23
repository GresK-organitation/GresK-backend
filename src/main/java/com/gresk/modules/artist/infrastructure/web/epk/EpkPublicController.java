package com.gresk.modules.artist.infrastructure.web.epk;

import com.gresk.modules.artist.application.port.in.epk.ResolvePublicEpkDownloadUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "EPK público", description = "Descarga de materiales de prensa con un enlace compartido")
@RestController
@RequestMapping("/api/v1/public/epk")
@RequiredArgsConstructor
public class EpkPublicController {

    private final ResolvePublicEpkDownloadUseCase resolveDownload;

    @GetMapping("/{token}")
    @Operation(summary = "Descargar un material compartido", description = "No pide cuenta. Cada visita cuenta como una descarga.")
    @ApiResponse(responseCode = "302", description = "Redirige al fichero")
    @ApiResponse(responseCode = "404", description = "El enlace no existe")
    @ApiResponse(responseCode = "410", description = "El enlace ha caducado, se ha retirado o no le quedan descargas")
    public ResponseEntity<Void> download(@PathVariable String token) {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(resolveDownload.execute(token))).build();
    }
}
