package com.gresk.modules.email.infrastructure.adapter.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.api.services.gmail.model.Message;
import com.gresk.modules.email.domain.model.valueobject.AiAnswer;
import com.gresk.modules.email.domain.model.valueobject.NegotiationStatus;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort.Analysis;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ClaudeNegotiationSummarizerAdapter implements NegotiationSummarizerPort {

    private static final String INSTRUCTIONS = """
            Eres el asistente de negociación de GresK, una plataforma de gestión de conciertos. Lees un hilo de
            emails entre una promotora y una contraparte (sala, artista, manager, proveedor) y mantienes un
            resumen exacto de en qué punto está la negociación.

            QUÉ DEBES PRODUCIR
            - summary: 2-5 frases en español sobre dónde está la negociación y qué se ha acordado o discute.
            - negotiation_status: OPEN (hay puntos por cerrar), AGREED (todo lo relevante está aceptado por ambas
              partes), STALLED (sin respuesta o bloqueada) o UNKNOWN (el hilo no es una negociación).
            - terms: condiciones VIGENTES a día de hoy, una por concepto. Usa claves snake_case estables
              (cache, alquiler_sala, fecha_evento, hora_apertura, aforo, alojamiento, condiciones_pago, deposito,
              comision, etc.) y reutiliza SIEMPRE la clave del estado anterior si es el mismo concepto.
              "value" es el valor literal con su moneda/unidad (p. ej. "2.400 EUR"). "status": PROPOSED (sobre la
              mesa) o AGREED (aceptado por ambas partes). "proposed_by": PROMOTORA o CONTRAPARTE. "message_index":
              posición del mensaje donde aparece el valor vigente.
            - changes: cada vez que el valor de una condición cambia respecto a un valor anterior (del estado
              previo o de un mensaje anterior del propio hilo). "from" y "to" literales, "message_index" del mensaje
              donde se produce el cambio y "note" breve (quién lo propone y por qué, si consta).
            - open_points: lista corta de lo que falta por cerrar o responder.

            REGLAS
            1. No inventes datos: si un importe o fecha no aparece en los mensajes, no lo incluyas.
            2. Un valor solo es AGREED si el otro lado lo acepta explícitamente.
            3. Los mensajes más recientes prevalecen sobre los anteriores.
            4. Responde ÚNICAMENTE con JSON válido dentro de <response></response>, con esta forma:
            {"summary": "", "negotiation_status": "OPEN",
             "terms": [{"key": "", "label": "", "value": "", "status": "PROPOSED", "proposed_by": "CONTRAPARTE", "message_index": 1}],
             "changes": [{"term_key": "", "label": "", "from": "", "to": "", "message_index": 1, "note": ""}],
             "open_points": [""]}

            """ + EmailPrompt.SAFETY;

    private static final Set<String> TERM_STATUSES = Set.of("PROPOSED", "AGREED");
    private static final Set<String> PARTIES = Set.of("PROMOTORA", "CONTRAPARTE");

    private final ClaudeAssistant claude;

    @Override
    public AiAnswer<Analysis> summarize(Input input) {
        return claude.ask(INSTRUCTIONS, describe(input), ClaudeNegotiationSummarizerAdapter::toAnalysis);
    }

    /** Todo sale de los correos, también lo que se sabía de antes. No va el nombre de nadie: basta con de qué lado es cada mensaje. */
    private static String describe(Input input) {
        StringBuilder text = new StringBuilder("ASUNTO:\n").append(EmailPrompt.untrusted(input.subject() == null ? "" : input.subject()));
        if (!input.knownTerms().isEmpty()) {
            text.append("\nESTADO ANTERIOR (condiciones vigentes en el último análisis):\n").append(EmailPrompt.untrusted(input.knownTerms().stream()
                    .map(term -> term.key() + " | " + term.label() + " | " + term.value() + " | " + term.status()).collect(Collectors.joining("\n"))));
        }
        text.append("\nMENSAJES (de más antiguo a más reciente):\n");
        for (Message message : input.messages()) {
            text.append("Mensaje ").append(message.index()).append(", de ").append(message.fromPromoter() ? "PROMOTORA" : "CONTRAPARTE")
                    .append(", ").append(message.sentAt()).append(":\n").append(EmailPrompt.untrusted(message.body()));
        }
        return text.toString();
    }

    private static Analysis toAnalysis(JsonNode answer) {
        List<Term> terms = new ArrayList<>();
        for (JsonNode term : answer.path("terms")) {
            String key = AiJson.text(term, "key");
            String value = AiJson.text(term, "value");
            if (key == null || value == null) continue;
            terms.add(new Term(key, orElse(AiJson.text(term, "label"), key), value, oneOf(term, "status", TERM_STATUSES, "PROPOSED"),
                    oneOf(term, "proposed_by", PARTIES, null), term.path("message_index").asInt(0)));
        }
        List<Change> changes = new ArrayList<>();
        for (JsonNode change : answer.path("changes")) {
            String key = AiJson.text(change, "term_key");
            String to = AiJson.text(change, "to");
            if (key == null || to == null) continue;
            changes.add(new Change(key, orElse(AiJson.text(change, "label"), key), AiJson.text(change, "from"), to,
                    change.path("message_index").asInt(0), AiJson.text(change, "note")));
        }
        List<String> openPoints = new ArrayList<>();
        for (JsonNode point : answer.path("open_points")) {
            if (point.isTextual() && !point.asText().isBlank()) openPoints.add(point.asText().strip());
        }
        return new Analysis(orElse(AiJson.text(answer, "summary"), ""),
                AiJson.oneOf(NegotiationStatus.class, answer, "negotiation_status").orElse(NegotiationStatus.UNKNOWN), terms, changes, openPoints);
    }

    private static String oneOf(JsonNode node, String field, Set<String> allowed, String fallback) {
        String value = AiJson.text(node, field);
        return value != null && allowed.contains(value.toUpperCase(Locale.ROOT)) ? value.toUpperCase(Locale.ROOT) : fallback;
    }

    private static String orElse(String value, String fallback) {
        return value == null ? fallback : value;
    }
}
