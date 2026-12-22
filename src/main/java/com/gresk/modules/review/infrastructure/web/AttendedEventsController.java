package com.gresk.modules.review.infrastructure.web;

import com.gresk.modules.review.application.usecase.GetUserAttendedEventsUseCase;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Vive aquí, y no en {@code user}, porque cada concierto lleva la reseña del fan o que está por valorar. */
@RestController
@RequestMapping("/api/v1/users/me/events")
@Tag(name = "Reviews")
@RequiredArgsConstructor
public class AttendedEventsController {

    private final GetUserAttendedEventsUseCase getAttendedEvents;
    private final SecurityContextService security;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Los conciertos a los que he ido", description = "Con mi reseña, si la he escrito.")
    @ApiResponse(responseCode = "200", description = "Conciertos ya empezados para los que tengo entrada")
    public List<AttendedEventResponse> myEvents() {
        return getAttendedEvents.execute(security.currentUserId());
    }
}
