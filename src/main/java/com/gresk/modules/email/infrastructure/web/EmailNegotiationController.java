package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.port.in.GetEmailNegotiationUseCase;
import com.gresk.modules.email.application.port.in.ListShowNegotiationsUseCase;
import com.gresk.modules.email.application.port.in.SummarizeThreadUseCase;
import com.gresk.modules.email.infrastructure.web.dto.NegotiationResponse;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promoters/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Negociaciones", description = "En qué punto está cada conversación, según la IA")
public class EmailNegotiationController {

    private final GetEmailNegotiationUseCase getNegotiation;
    private final SummarizeThreadUseCase summarizeThread;
    private final ListShowNegotiationsUseCase listOfShow;
    private final EmailWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/emails/{emailId}/negotiation")
    @Operation(summary = "La negociación de la conversación de un correo")
    @ApiResponse(responseCode = "200", description = "El resumen, las condiciones que valen hoy y cómo han cambiado")
    @ApiResponse(responseCode = "204", description = "Todavía no se ha resumido")
    @ApiResponse(responseCode = "404", description = "El correo no existe o es de otra promotora")
    public ResponseEntity<NegotiationResponse> ofEmail(@PathVariable UUID emailId) {
        return getNegotiation.execute(emailId, security.currentUserId()).map(mapper::toResponse).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/emails/{emailId}/negotiation/refresh")
    @Operation(summary = "Volver a resumir la negociación", description = "Espera a la IA: puede tardar unos segundos.")
    @ApiResponse(responseCode = "200", description = "El resumen nuevo")
    @ApiResponse(responseCode = "404", description = "El correo no existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "El correo no pertenece a ninguna conversación")
    @ApiResponse(responseCode = "429", description = "Se ha gastado el límite de IA de hoy")
    @ApiResponse(responseCode = "502", description = "La IA no contesta")
    public NegotiationResponse refresh(@PathVariable UUID emailId) {
        return mapper.toResponse(summarizeThread.refresh(emailId, security.currentUserId()));
    }

    @GetMapping("/shows/{showId}/negotiations")
    @Operation(summary = "Las negociaciones de una producción", description = "Una por conversación, la más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de negociaciones")
    @ApiResponse(responseCode = "404", description = "La producción no existe o es de otra promotora")
    public PageResponse<NegotiationResponse> ofShow(@PathVariable UUID showId, @RequestParam(defaultValue = "0") int page,
                                                    @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listOfShow.execute(showId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
