package com.gresk.modules.email.infrastructure.adapter.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;
import com.gresk.modules.email.domain.model.valueobject.ClassificationSource;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

/** Lee las respuestas de los modelos, que no siempre vienen como se piden. Un valor raro se ignora; lo que no es un JSON, no vale. */
@Component
@RequiredArgsConstructor
class AiJson {

    private static final String OPEN = "<response>";
    private static final String CLOSE = "</response>";

    private final ObjectMapper json;

    /** Vacío si no hay un objeto JSON: también si la respuesta se ha cortado por larga. */
    Optional<JsonNode> parse(String answer) {
        if (answer == null) return Optional.empty();
        try {
            return Optional.ofNullable(json.readTree(withoutFences(insideTag(answer)))).filter(JsonNode::isObject);
        } catch (JsonProcessingException e) {
            return Optional.empty();
        }
    }

    ClassificationResult classification(JsonNode node, ClassificationSource source) {
        return oneOf(EmailClassification.class, node, "classification")
                .map(type -> new ClassificationResult(type, node.path("confidence").asDouble(0), source))
                .orElseGet(() -> ClassificationResult.unknown(source));
    }

    /** Null si no trae un rider. */
    Map<String, Object> object(JsonNode node, String field) {
        return node.path(field).isObject() ? json.convertValue(node.path(field), new TypeReference<>() {}) : null;
    }

    static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isValueNode() && !value.isNull() && !value.asText().isBlank() ? value.asText().strip() : null;
    }

    static <E extends Enum<E>> Optional<E> oneOf(Class<E> type, JsonNode node, String field) {
        String value = text(node, field);
        return Arrays.stream(type.getEnumConstants()).filter(option -> option.name().equalsIgnoreCase(value)).findFirst();
    }

    private static String insideTag(String text) {
        int start = text.indexOf(OPEN);
        int end = text.lastIndexOf(CLOSE);
        return start >= 0 && end > start ? text.substring(start + OPEN.length(), end) : text;
    }

    /** Sin el bloque {@code ```json … ```} en el que a veces lo envuelven. */
    private static String withoutFences(String text) {
        String clean = text.strip();
        int firstLine = clean.indexOf('\n');
        int lastFence = clean.lastIndexOf("```");
        return clean.startsWith("```") && firstLine >= 0 && lastFence > firstLine ? clean.substring(firstLine + 1, lastFence) : clean;
    }
}
