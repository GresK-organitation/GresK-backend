package com.gresk.modules.review.infrastructure.web;

import com.gresk.modules.review.application.port.in.GetAttendedEventsUseCase;
import com.gresk.modules.review.infrastructure.web.dto.AttendedEventResponse;
import com.gresk.modules.review.infrastructure.web.mapper.ReviewWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Vive aquí, y no en {@code user}, porque cada concierto lleva la reseña del fan o que está por valorar. */
@RestController
@RequestMapping("/api/v1/users/me/events")
@Tag(name = "Reseñas")
@RequiredArgsConstructor
public class AttendedEventsController {

    private final GetAttendedEventsUseCase getAttendedEvents;
    private final ReviewWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Los conciertos a los que he ido", description = "Con mi reseña, si la he escrito. El más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de conciertos ya empezados para los que tengo entrada")
    public PageResponse<AttendedEventResponse> listMine(@RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getAttendedEvents.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
