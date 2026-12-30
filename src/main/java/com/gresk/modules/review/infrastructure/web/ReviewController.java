package com.gresk.modules.review.infrastructure.web;

import com.gresk.modules.review.application.port.in.AddReviewLikeUseCase;
import com.gresk.modules.review.application.port.in.GetEventRatingStatsUseCase;
import com.gresk.modules.review.application.port.in.GetEventReviewsUseCase;
import com.gresk.modules.review.application.port.in.GetFollowingReviewsUseCase;
import com.gresk.modules.review.application.port.in.GetUserReviewsUseCase;
import com.gresk.modules.review.application.port.in.RemoveReviewLikeUseCase;
import com.gresk.modules.review.application.port.in.SubmitReviewUseCase;
import com.gresk.modules.review.application.port.in.UpdateReviewUseCase;
import com.gresk.modules.review.infrastructure.web.dto.EventRatingStatsResponse;
import com.gresk.modules.review.infrastructure.web.dto.FollowingReviewResponse;
import com.gresk.modules.review.infrastructure.web.dto.ReviewResponse;
import com.gresk.modules.review.infrastructure.web.dto.SubmitReviewRequest;
import com.gresk.modules.review.infrastructure.web.dto.UpdateReviewRequest;
import com.gresk.modules.review.infrastructure.web.mapper.ReviewWebMapper;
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
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/reviews")
@Tag(name = "Reseñas", description = "Valoraciones de los conciertos")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class ReviewController {

    private final SubmitReviewUseCase submitReview;
    private final UpdateReviewUseCase updateReview;
    private final AddReviewLikeUseCase addLike;
    private final RemoveReviewLikeUseCase removeLike;
    private final GetUserReviewsUseCase getUserReviews;
    private final GetEventReviewsUseCase getEventReviews;
    private final GetFollowingReviewsUseCase getFollowingReviews;
    private final GetEventRatingStatsUseCase getEventRatingStats;
    private final ReviewWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Valorar un concierto", description = "Hace falta una entrada escaneada en la puerta. Suma puntos de fidelidad.")
    @ApiResponse(responseCode = "201", description = "Publicada; `Location` apunta a ella")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No tengo entrada para ese evento")
    @ApiResponse(responseCode = "409", description = "Ya lo he valorado")
    @ApiResponse(responseCode = "422", description = "Mi entrada no se escaneó, o atributos no válidos (ver `code`)")
    public ResponseEntity<ReviewResponse> submit(@Valid @RequestBody SubmitReviewRequest request) {
        ReviewResponse created = mapper.toResponse(submitReview.execute(request.toCommand(security.currentUserId())));
        return ResponseEntity.created(URI.create("/api/v1/reviews/" + created.reviewId())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corregir mi reseña", description = "Sustituye todo el contenido. Los puntos no cambian.")
    @ApiResponse(responseCode = "200", description = "La reseña corregida")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    @ApiResponse(responseCode = "409", description = "Se ha cambiado a la vez desde otro sitio")
    @ApiResponse(responseCode = "422", description = "Atributos no válidos")
    public ReviewResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateReviewRequest request) {
        return mapper.toResponse(updateReview.execute(request.toCommand(id, security.currentUserId())));
    }

    @GetMapping("/users/me")
    @Operation(summary = "Mis reseñas", description = "La más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de reseñas")
    public PageResponse<ReviewResponse> listMine(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getUserReviews.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/events/{eventId}")
    @Operation(summary = "Reseñas de un evento", description = "Solo las publicadas, la más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de reseñas")
    public PageResponse<ReviewResponse> listByEvent(@PathVariable UUID eventId, @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getEventReviews.execute(eventId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/following")
    @Operation(summary = "Reseñas de la gente a la que sigo", description = "La más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de reseñas con su autor y su evento")
    public PageResponse<FollowingReviewResponse> listFollowing(@RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getFollowingReviews.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/events/{eventId}/stats")
    @Operation(summary = "Medias de un evento", description = "Solo cuentan las reseñas de quien entró de verdad.")
    @ApiResponse(responseCode = "200", description = "Las medias")
    @ApiResponse(responseCode = "404", description = "No existe el evento")
    public EventRatingStatsResponse stats(@PathVariable UUID eventId) {
        return mapper.toResponse(getEventRatingStats.execute(eventId));
    }

    @PostMapping("/{id}/likes")
    @Operation(summary = "Me gusta una reseña")
    @ApiResponse(responseCode = "200", description = "La reseña con sus «me gusta»")
    @ApiResponse(responseCode = "404", description = "No existe")
    @ApiResponse(responseCode = "409", description = "Ya me gustaba")
    public ReviewResponse like(@PathVariable UUID id) {
        return mapper.toResponse(addLike.like(id, security.currentUserId()));
    }

    @DeleteMapping("/{id}/likes")
    @Operation(summary = "Ya no me gusta una reseña")
    @ApiResponse(responseCode = "200", description = "La reseña con sus «me gusta»")
    @ApiResponse(responseCode = "404", description = "No existe")
    public ReviewResponse unlike(@PathVariable UUID id) {
        return mapper.toResponse(removeLike.unlike(id, security.currentUserId()));
    }
}
