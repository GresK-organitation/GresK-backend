package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.usecase.GetEmailNegotiationUseCase;
import com.gresk.modules.email.application.usecase.ListShowNegotiationsUseCase;
import com.gresk.modules.email.application.usecase.RefreshEmailNegotiationUseCase;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.infrastructure.web.dto.NegotiationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Estado de la negociación de un hilo de emails, mantenido por IA. */
@Tag(name = "Email Negotiation", description = "Resumen de negociación por hilo con condiciones vigentes y cambios")
@RestController
@RequestMapping("/api/v1/promoters/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class EmailNegotiationController {

    private final GetEmailNegotiationUseCase     getNegotiation;
    private final RefreshEmailNegotiationUseCase refreshNegotiation;
    private final ListShowNegotiationsUseCase    listForShow;

    @Operation(summary = "Negociación del hilo de un email",
            description = "204 si aún no hay resumen (hilo de un solo mensaje sin vincular, o IA pendiente).")
    @GetMapping("/emails/{emailId}/negotiation")
    public ResponseEntity<NegotiationResponse> forEmail(@PathVariable UUID emailId,
                                                        @AuthenticationPrincipal String promoterId) {
        return getNegotiation.execute(emailId, UUID.fromString(promoterId))
                .map(n -> ResponseEntity.ok(toResponse(n)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Operation(summary = "Regenerar el resumen de la negociación del hilo")
    @ApiResponse(responseCode = "502", description = "La IA no pudo generar el resumen")
    @PostMapping("/emails/{emailId}/negotiation/refresh")
    public ResponseEntity<NegotiationResponse> refresh(@PathVariable UUID emailId,
                                                       @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(toResponse(refreshNegotiation.execute(emailId, UUID.fromString(promoterId))));
    }

    @Operation(summary = "Negociaciones de una producción",
            description = "Una por cada hilo con emails vinculados a la producción, la más reciente primero.")
    @GetMapping("/shows/{showId}/negotiations")
    public ResponseEntity<List<NegotiationResponse>> forShow(@PathVariable UUID showId,
                                                             @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(listForShow.execute(showId, UUID.fromString(promoterId))
                .stream().map(EmailNegotiationController::toResponse).toList());
    }

    private static NegotiationResponse toResponse(ThreadNegotiation n) {
        return new NegotiationResponse(
                n.getThreadId(), n.getSubject(), n.getSummary(), n.getStatus().name(),
                n.getTerms().stream().map(t -> new NegotiationResponse.Term(
                        t.key(), t.label(), t.value(), t.status(), t.proposedBy(), t.sourceEmailId(), t.updatedAt())).toList(),
                n.getChanges().stream().map(c -> new NegotiationResponse.Change(
                        c.termKey(), c.label(), c.from(), c.to(), c.emailId(), c.at(), c.note())).toList(),
                n.getOpenPoints(), n.getMessageCount(), n.getLastEmailId(), n.getLastEmailAt(), n.getUpdatedAt());
    }
}
