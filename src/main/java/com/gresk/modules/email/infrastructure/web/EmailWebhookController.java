package com.gresk.modules.email.infrastructure.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.infrastructure.adapter.gmail.GmailSyncService;
import com.gresk.modules.email.infrastructure.adapter.gmail.PubSubPushVerifier;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;

/**
 * Push endpoint de Gmail Pub/Sub. Google envía un POST con el envelope
 * {"message": {"data": base64({"emailAddress", "historyId"})}}.
 * {@link PubSubPushVerifier} comprueba que lo manda Google y se responde rápido:
 * la sincronización real es asíncrona.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/email/gmail/webhook")
@RequiredArgsConstructor
@Tag(name = "GmailWebhook", description = "Avisos de correo nuevo que manda Gmail por Pub/Sub")
public class EmailWebhookController {

    private final PubSubPushVerifier verifier;
    private final GmailSyncService   syncService;
    private final ObjectMapper       objectMapper;

    @PostMapping
    @Operation(summary = "Recibir un aviso de correo nuevo")
    @ApiResponse(responseCode = "204", description = "Aviso aceptado; el correo se sincroniza después")
    @ApiResponse(responseCode = "401", description = "El aviso no viene de Google")
    public ResponseEntity<Void> receive(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                                        @RequestParam(value = "token", required = false) String token,
                                        @RequestBody PubSubPushRequest request) {
        verifier.verify(authorization, token);

        try {
            JsonNode payload = objectMapper.readTree(
                    Base64.getDecoder().decode(request.message().data()));
            String emailAddress = payload.path("emailAddress").asText(null);
            Long historyId = payload.hasNonNull("historyId")
                    ? payload.get("historyId").asLong()
                    : null;

            if (emailAddress == null || historyId == null) {
                log.warn("Gmail webhook: malformed notification payload");
            } else {
                syncService.sync(emailAddress, historyId);
            }
        } catch (Exception e) {
            // Se responde 2xx igualmente: un error de parseo no se arregla
            // con las redeliveries infinitas de Pub/Sub
            log.error("Gmail webhook: cannot decode notification: {}", e.getMessage());
        }

        return ResponseEntity.noContent().build();
    }

    public record PubSubPushRequest(PubSubMessage message, String subscription) {
        public record PubSubMessage(String data, String messageId) {}
    }
}
