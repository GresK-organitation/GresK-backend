package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.dto.EventEmailSummary;
import com.gresk.modules.email.application.port.in.GetEventEmailSummaryUseCase;
import com.gresk.modules.email.application.port.in.ListEventEmailsUseCase;
import com.gresk.modules.email.infrastructure.web.dto.EmailResponse;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promoters/me/events/{eventId}/emails")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Emails de un evento", description = "Lo que se ha hablado por correo de un evento")
public class EventEmailController {

    private final ListEventEmailsUseCase listEmails;
    private final GetEventEmailSummaryUseCase getSummary;
    private final EmailWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Los correos de un evento", description = "El más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de correos, sin el texto")
    @ApiResponse(responseCode = "404", description = "El evento no existe o es de otra promotora")
    public PageResponse<EmailResponse> list(@PathVariable UUID eventId, @RequestParam(defaultValue = "0") int page,
                                            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listEmails.execute(eventId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/summary")
    @Operation(summary = "Los correos de un evento, de un vistazo", description = """
            Cuántos hay de cada tipo, los datos que ha encontrado la IA, lo que queda por revisar y el rider que vale.""")
    @ApiResponse(responseCode = "200", description = "El resumen", content = @Content(examples = @ExampleObject("""
            {"eventId": "7f8b1c52-6a0e-4f0b-8e2d-0d7a5e6b9c11", "eventName": "Festival Indie", "emailCount": 12, "lastEmailAt": "2026-06-10T18:30:00Z",
             "pendingActions": 2, "classificationCounts": {"RIDER": 3, "HORARIO": 2}, "keyEntities": {"cache_acordado": "1800 EUR"}, "riderVersion": 2,
             "riderLastUpdated": "2026-06-09T10:00:00Z", "riderPendingItems": ["6 monitores de escenario"], "pendingDrafts": 1}""")))
    @ApiResponse(responseCode = "404", description = "El evento no existe o es de otra promotora")
    public EventEmailSummary summary(@PathVariable UUID eventId) {
        return getSummary.execute(eventId, security.currentUserId());
    }
}
