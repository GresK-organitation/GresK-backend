package com.gresk.modules.trends.infrastructure.web;

import com.gresk.modules.trends.application.port.in.HideChronicleUseCase;
import com.gresk.modules.trends.application.port.in.ListFeedSourcesUseCase;
import com.gresk.modules.trends.application.port.in.RegisterFeedSourceUseCase;
import com.gresk.modules.trends.application.port.in.ReviewFeedSourceUseCase;
import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.infrastructure.web.dto.FeedSourceResponse;
import com.gresk.modules.trends.infrastructure.web.dto.RegisterFeedSourceRequest;
import com.gresk.modules.trends.infrastructure.web.mapper.TrendsWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tendencias/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Crónicas (admin)", description = "Qué medios se leen y qué crónicas se retiran")
@RequiredArgsConstructor
public class FeedSourceAdminController {

    private final RegisterFeedSourceUseCase registerFeedSource;
    private final ListFeedSourcesUseCase listFeedSources;
    private final ReviewFeedSourceUseCase reviewFeedSource;
    private final HideChronicleUseCase hideChronicle;
    private final TrendsWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/feed-sources")
    @Operation(summary = "Añadir un medio", description = "Queda pendiente: no se lee hasta que se aprueba.")
    @ApiResponse(responseCode = "201", description = "El medio, con la dirección del listado en `Location`")
    @ApiResponse(responseCode = "400", description = "Falta el nombre o alguna dirección no es una web")
    @ApiResponse(responseCode = "409", description = "Ese feed ya está registrado")
    public ResponseEntity<FeedSourceResponse> register(@Valid @RequestBody RegisterFeedSourceRequest request) {
        FeedSourceResponse source = mapper.toResponse(registerFeedSource.execute(request.toCommand()));
        return ResponseEntity.created(URI.create("/api/v1/tendencias/admin/feed-sources")).body(source);
    }

    @GetMapping("/feed-sources")
    @Operation(summary = "Los medios", description = "En cualquier estado, el último registrado primero.")
    @ApiResponse(responseCode = "200", description = "Una página de medios")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<FeedSourceResponse> list(@RequestParam(defaultValue = "0") int page,
                                                 @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listFeedSources.execute(PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PutMapping("/feed-sources/{id}/approve")
    @Operation(summary = "Aprobar un medio", description = "Desde la próxima lectura, todo lo que traiga se publica solo. También vale para uno rechazado.")
    @ApiResponse(responseCode = "200", description = "El medio, ya aprobado")
    @ApiResponse(responseCode = "404", description = "No existe")
    public FeedSourceResponse approve(@PathVariable UUID id) {
        return mapper.toResponse(reviewFeedSource.approve(FeedSourceId.of(id), security.currentUserId()));
    }

    @PutMapping("/feed-sources/{id}/reject")
    @Operation(summary = "Rechazar un medio", description = "Deja de leerse. Sus crónicas ya publicadas se quedan; se retiran una a una.")
    @ApiResponse(responseCode = "200", description = "El medio, ya rechazado")
    @ApiResponse(responseCode = "404", description = "No existe")
    @ApiResponse(responseCode = "409", description = "Ya estaba rechazado")
    public FeedSourceResponse reject(@PathVariable UUID id) {
        return mapper.toResponse(reviewFeedSource.reject(FeedSourceId.of(id), security.currentUserId()));
    }

    @PutMapping("/chronicles/{id}/hide")
    @Operation(summary = "Ocultar una crónica", description = "No vuelve a salir, aunque siga en el feed de su medio.")
    @ApiResponse(responseCode = "204", description = "Oculta")
    @ApiResponse(responseCode = "404", description = "No existe")
    @ApiResponse(responseCode = "409", description = "Ya estaba oculta")
    public ResponseEntity<Void> hide(@PathVariable UUID id) {
        hideChronicle.execute(ChronicleId.of(id));
        return ResponseEntity.noContent().build();
    }
}
