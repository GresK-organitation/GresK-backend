package com.gresk.modules.agenda.infrastructure.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.agenda.application.command.HandleCalendarWebhookCommand;
import com.gresk.modules.agenda.application.port.in.HandleCalendarWebhookUseCase;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Públicos: los llaman Google y Microsoft. Cada cuenta tiene su propio secreto, que se comprueba antes de contestar. */
@Slf4j
@RestController
@RequestMapping("/api/v1/agenda/calendar-sync/webhook")
@Tag(name = "Avisos de calendario", description = "Lo que mandan Google y Microsoft cuando cambia un calendario")
@SecurityRequirements
@RequiredArgsConstructor
public class CalendarWebhookController {

    /** Lo que Google manda al abrir el canal, sin que haya cambiado nada. */
    private static final String CHANNEL_OPENED = "sync";

    private final HandleCalendarWebhookUseCase handleWebhook;
    private final ObjectMapper json;

    @PostMapping("/google")
    @Operation(summary = "Recibir un aviso de cambios de Google Calendar")
    @ApiResponse(responseCode = "200", description = "Aviso aceptado; el calendario se sincroniza después")
    @ApiResponse(responseCode = "401", description = "Canal desconocido o token de canal incorrecto")
    public void google(@RequestHeader("X-Goog-Channel-ID") String channelId,
                       @RequestHeader(value = "X-Goog-Channel-Token", required = false) String channelToken,
                       @RequestHeader(value = "X-Goog-Resource-State", required = false) String resourceState) {
        if (CHANNEL_OPENED.equals(resourceState)) return;
        handleWebhook.execute(new HandleCalendarWebhookCommand(CalendarProvider.GOOGLE, channelId, channelToken));
    }

    /** Un aviso puede traer cambios de varias suscripciones: se atienden las válidas y solo falla si no hay ninguna. */
    @PostMapping(value = "/outlook", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Recibir un aviso de cambios de Outlook")
    @ApiResponse(responseCode = "200", description = "Eco del `validationToken` al crear la suscripción")
    @ApiResponse(responseCode = "202", description = "Aviso aceptado; el calendario se sincroniza después")
    @ApiResponse(responseCode = "401", description = "Suscripción desconocida o `clientState` incorrecto")
    public ResponseEntity<String> outlook(@RequestParam(required = false) String validationToken, @RequestBody(required = false) String body) {
        if (validationToken != null) return ResponseEntity.ok(validationToken);
        int accepted = 0;
        int rejected = 0;
        for (JsonNode notification : notifications(body)) {
            try {
                handleWebhook.execute(new HandleCalendarWebhookCommand(CalendarProvider.OUTLOOK,
                        notification.path("subscriptionId").asText(""), notification.path("clientState").asText(null)));
                accepted++;
            } catch (InvalidWebhookCredentialsException e) {
                rejected++;
            }
        }
        if (accepted == 0 && rejected > 0) throw new InvalidWebhookCredentialsException();
        return ResponseEntity.accepted().build();
    }

    /** Vacío si el cuerpo no se entiende: que Microsoft lo repita no lo arreglaría. */
    private Iterable<JsonNode> notifications(String body) {
        try {
            return json.readTree(body == null ? "" : body).path("value");
        } catch (JsonProcessingException e) {
            log.warn("Aviso de Outlook con un cuerpo que no es JSON");
            return List.of();
        }
    }
}
