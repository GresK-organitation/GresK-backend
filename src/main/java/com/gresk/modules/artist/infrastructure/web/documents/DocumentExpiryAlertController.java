package com.gresk.modules.artist.infrastructure.web.documents;

import com.gresk.modules.artist.application.port.in.documents.ListDocumentExpiryAlertsUseCase;
import com.gresk.modules.artist.application.port.in.documents.MarkDocumentExpiryAlertReadUseCase;
import com.gresk.modules.artist.infrastructure.web.dto.documents.DocumentExpiryAlertResponse;
import com.gresk.modules.artist.infrastructure.web.mapper.documents.DocumentExpiryAlertWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Avisos de documentación", description = "Documentos de músicos que caducan pronto o ya han caducado")
@RestController
@RequestMapping("/api/v1/promoter/document-expiry-alerts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class DocumentExpiryAlertController {

    private final ListDocumentExpiryAlertsUseCase listAlerts;
    private final MarkDocumentExpiryAlertReadUseCase markRead;
    private final DocumentExpiryAlertWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Ver mis avisos", description = "Primero los que están sin leer y, de ellos, los que antes caducan.")
    @ApiResponse(responseCode = "200", description = "Una página de avisos, vacía si no hay")
    public PageResponse<DocumentExpiryAlertResponse> list(@RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listAlerts.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PatchMapping("/{alertId}/read")
    @Operation(summary = "Marcar un aviso como leído")
    @ApiResponse(responseCode = "200", description = "Leído")
    @ApiResponse(responseCode = "404", description = "El aviso no existe o no es mío")
    public DocumentExpiryAlertResponse markRead(@PathVariable UUID alertId) {
        return mapper.toResponse(markRead.execute(alertId, security.currentUserId()));
    }
}
