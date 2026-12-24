package com.gresk.modules.email.infrastructure.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.application.port.in.HandleGmailNotificationUseCase;
import com.gresk.modules.email.infrastructure.adapter.gmail.PubSubPushVerifier;
import com.gresk.modules.email.infrastructure.web.dto.PubSubPushRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Base64;

/** Público: lo llama Pub/Sub. {@link PubSubPushVerifier} comprueba quién lo manda antes de mirar nada más. */
@Slf4j
@RestController
@RequestMapping("/api/v1/email/gmail/webhook")
@RequiredArgsConstructor
@SecurityRequirements
@Tag(name = "Avisos de Gmail", description = "Lo que manda Gmail por Pub/Sub cuando cambia un buzón")
public class GmailWebhookController {

    private final PubSubPushVerifier verifier;
    private final HandleGmailNotificationUseCase handleNotification;
    private final ObjectMapper json;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Recibir un aviso de correo nuevo", description = "El mismo aviso dos veces no hace nada la segunda.")
    @ApiResponse(responseCode = "204", description = "Aceptado; el correo se lee después. También si no se entiende: repetirlo no lo arreglaría")
    @ApiResponse(responseCode = "401", description = "No lo manda nuestra suscripción")
    public void receive(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                        @RequestParam(value = "token", required = false) String token, @Valid @RequestBody PubSubPushRequest request) {
        verifier.verify(authorization, token);
        JsonNode notification = decode(request.message().data());
        String address = notification.path("emailAddress").asText("");
        long historyId = notification.path("historyId").asLong(0);
        if (address.isBlank() || historyId <= 0) {
            log.warn("Aviso de Gmail que no se entiende");
            return;
        }
        handleNotification.execute(address, historyId);
    }

    private JsonNode decode(String data) {
        try {
            return json.readTree(Base64.getDecoder().decode(data));
        } catch (IllegalArgumentException | IOException e) {
            return json.createObjectNode();
        }
    }
}
