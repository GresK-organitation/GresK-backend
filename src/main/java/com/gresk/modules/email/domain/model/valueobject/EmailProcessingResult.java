package com.gresk.modules.email.domain.model.valueobject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Lo que se ha sacado de un correo. Las reglas y Ollama solo lo clasifican; Claude puede traer además datos, un rider y una respuesta propuesta.
 *
 * @param riderData null si el correo no trae un rider
 */
public record EmailProcessingResult(ClassificationResult classification, List<ExtractedEntity> entities, Map<String, Object> riderData,
                                    String suggestedReplySubject, String suggestedReplyBody) {

    public EmailProcessingResult {
        Objects.requireNonNull(classification, "classification");
        entities = entities == null ? List.of() : List.copyOf(entities);
        riderData = riderData == null || riderData.isEmpty() ? null : Collections.unmodifiableMap(new LinkedHashMap<>(riderData));
    }

    public static EmailProcessingResult classificationOnly(ClassificationResult classification) {
        return new EmailProcessingResult(classification, List.of(), null, null, null);
    }

    public boolean hasRiderData() {
        return riderData != null;
    }

    public record ExtractedEntity(ExtractedEntityType type, String key, String value, double confidence, String sourceSnippet, boolean requiresAction) {

        private static final int MAX_KEY = 200;

        public ExtractedEntity {
            if (key != null && key.length() > MAX_KEY) key = key.substring(0, MAX_KEY);
        }
    }
}
