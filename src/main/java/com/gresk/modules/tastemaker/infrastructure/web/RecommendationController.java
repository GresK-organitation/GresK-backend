package com.gresk.modules.tastemaker.infrastructure.web;

import com.gresk.modules.tastemaker.application.command.CreateRecommendationCommand;
import com.gresk.modules.tastemaker.application.port.in.CreateRecommendationUseCase;
import com.gresk.modules.tastemaker.application.port.in.GetRecommendationUseCase;
import com.gresk.modules.tastemaker.application.port.in.GetTastemakerFeedUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListOwnRecommendationsUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListPublishedRecommendationsUseCase;
import com.gresk.modules.tastemaker.application.port.in.PublishRecommendationUseCase;
import com.gresk.modules.tastemaker.application.port.in.RetractRecommendationUseCase;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.infrastructure.web.dto.CreateRecommendationRequest;
import com.gresk.modules.tastemaker.infrastructure.web.dto.RecommendationResponse;
import com.gresk.modules.tastemaker.infrastructure.web.mapper.TastemakerWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Recomendaciones", description = "Lo que recomiendan los creadores")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class RecommendationController {

    private final CreateRecommendationUseCase createRecommendation;
    private final PublishRecommendationUseCase publishRecommendation;
    private final RetractRecommendationUseCase retractRecommendation;
    private final GetRecommendationUseCase getRecommendation;
    private final ListPublishedRecommendationsUseCase listPublished;
    private final ListOwnRecommendationsUseCase listOwn;
    private final GetTastemakerFeedUseCase getFeed;
    private final TastemakerWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/tastemakers/recommendations")
    @Operation(summary = "Escribir una recomendación", description = "Nace en borrador. Hay que ser un creador en activo.")
    @ApiResponse(responseCode = "201", description = "Creada; `Location` apunta a ella")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "403", description = "Mi perfil de creador está retirado")
    @ApiResponse(responseCode = "404", description = "No soy creador")
    @ApiResponse(responseCode = "422", description = "Está patrocinada y no dice por quién")
    public ResponseEntity<RecommendationResponse> create(@Valid @RequestBody CreateRecommendationRequest request) {
        Recommendation recommendation = createRecommendation.execute(new CreateRecommendationCommand(security.currentUserId(),
                request.targetType(), request.targetId(), request.note(), request.sponsored(), request.sponsorName()));
        return ResponseEntity.created(URI.create("/api/v1/tastemakers/recommendations/" + recommendation.getId().value()))
                .body(mapper.toResponse(recommendation));
    }

    @PostMapping("/tastemakers/recommendations/{id}/publish")
    @Operation(summary = "Publicar una recomendación mía", description = "El servidor calcula si hay conflicto de interés.")
    @ApiResponse(responseCode = "200", description = "Publicada")
    @ApiResponse(responseCode = "403", description = "Mi perfil de creador está retirado")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    @ApiResponse(responseCode = "422", description = "Ya estaba publicada o se retiró")
    public RecommendationResponse publish(@PathVariable UUID id) {
        return mapper.toResponse(publishRecommendation.execute(id, security.currentUserId()));
    }

    @PostMapping("/tastemakers/recommendations/{id}/retract")
    @Operation(summary = "Retirar una recomendación mía publicada")
    @ApiResponse(responseCode = "200", description = "Retirada")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    @ApiResponse(responseCode = "422", description = "No estaba publicada")
    public RecommendationResponse retract(@PathVariable UUID id) {
        return mapper.toResponse(retractRecommendation.execute(id, security.currentUserId()));
    }

    @GetMapping("/tastemakers/recommendations/{id}")
    @Operation(summary = "Leer una recomendación", description = "Publicada, o mía en cualquier estado.")
    @ApiResponse(responseCode = "200", description = "La recomendación")
    @ApiResponse(responseCode = "404", description = "No existe o no la puedo ver")
    public RecommendationResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getRecommendation.execute(id, security.currentUserId()));
    }

    @GetMapping("/tastemakers/{id}/recommendations")
    @Operation(summary = "Lo que ha publicado un creador", description = "Lo último primero.")
    @ApiResponse(responseCode = "200", description = "Una página de recomendaciones")
    public PageResponse<RecommendationResponse> published(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listPublished.execute(id, PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/tastemakers/{id}/recommendations/manage")
    @Operation(summary = "Todas mis recomendaciones", description = "También los borradores y las retiradas. La más nueva primero.")
    @ApiResponse(responseCode = "200", description = "Una página de recomendaciones")
    @ApiResponse(responseCode = "404", description = "El perfil no existe o no es mío")
    public PageResponse<RecommendationResponse> own(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listOwn.execute(id, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/users/me/tastemaker-feed")
    @Operation(summary = "Lo último de los creadores a los que sigo", description = "Por fecha de publicación.")
    @ApiResponse(responseCode = "200", description = "Una página de recomendaciones")
    public PageResponse<RecommendationResponse> feed(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getFeed.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
