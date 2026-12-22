package com.gresk.modules.agenda.infrastructure.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.agenda.application.command.HandleCalendarWebhookCommand;
import com.gresk.modules.agenda.application.port.in.HandleCalendarWebhookUseCase;
import com.gresk.modules.agenda.domain.model.CalendarProvider;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints públicos (permitAll en SecurityConfig) que reciben las notificaciones push de
 * Google Calendar (canal watch) y Microsoft Graph (suscripción). A diferencia del webhook
 * de Gmail — que resuelve la cuenta por email y usa un token estático compartido — aquí cada
 * cuenta tiene su propio {@code clientStateSecret} y la resolución es por id de canal/suscripción.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/agenda/calendar-sync/webhook")
@RequiredArgsConstructor
@Tag(name = "CalendarWebhook", description = "Recepción de notificaciones push de Google Calendar / Microsoft Graph")
public class CalendarWebhookController {

    private final HandleCalendarWebhookUseCase handleCalendarWebhookUseCase;
    private final ObjectMapper objectMapper;

    @PostMapping("/google")
    @Operation(summary = "Recibir un aviso de cambios de Google Calendar")
    @ApiResponse(responseCode = "200", description = "Aviso aceptado; el calendario se sincroniza después")
    @ApiResponse(responseCode = "401", description = "Canal desconocido o token de canal incorrecto")
    public ResponseEntity<Void> google(@RequestHeader("X-Goog-Channel-ID") String channelId,
                                        @RequestHeader(value = "X-Goog-Channel-Token", required = false) String channelToken,
                                        @RequestHeader(value = "X-Goog-Resource-State", required = false) String resourceState) {
        if (!"sync".equals(resourceState)) {
            handleCalendarWebhookUseCase.execute(
                    new HandleCalendarWebhookCommand(channelId, CalendarProvider.GOOGLE.name(), channelToken));
        }
        return ResponseEntity.ok().build();
    }

    /** Un aviso puede traer cambios de varias suscripciones: se atienden las válidas y solo falla si no hay ninguna. */
    @PostMapping(value = "/outlook", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Recibir un aviso de cambios de Outlook")
    @ApiResponse(responseCode = "200", description = "Eco del validationToken al crear la suscripción")
    @ApiResponse(responseCode = "202", description = "Aviso aceptado; el calendario se sincroniza después")
    @ApiResponse(responseCode = "401", description = "Suscripción desconocida o clientState incorrecto")
    public ResponseEntity<String> outlook(@RequestParam(required = false) String validationToken,
                                           @RequestBody(required = false) String rawBody) {
        // Handshake de validación de la suscripción (Microsoft Graph exige eco en texto plano).
        if (validationToken != null) {
            return ResponseEntity.status(HttpStatus.OK).body(validationToken);
        }
        int accepted = 0;
        int rejected = 0;
        for (JsonNode notification : notifications(rawBody)) {
            try {
                handleCalendarWebhookUseCase.execute(new HandleCalendarWebhookCommand(
                        notification.path("subscriptionId").asText(""), CalendarProvider.OUTLOOK.name(),
                        notification.path("clientState").asText(null)));
                accepted++;
            } catch (InvalidWebhookCredentialsException e) {
                rejected++;
            }
        }
        if (accepted == 0 && rejected > 0) throw new InvalidWebhookCredentialsException();
        return ResponseEntity.accepted().build();
    }

    /** Vacío si el cuerpo no se entiende: que Microsoft lo repita no lo arreglaría. */
    private Iterable<JsonNode> notifications(String rawBody) {
        try {
            return objectMapper.readTree(rawBody == null ? "" : rawBody).path("value");
        } catch (JsonProcessingException e) {
            log.warn("Could not parse Outlook webhook payload");
            return List.of();
        }
    }
}
