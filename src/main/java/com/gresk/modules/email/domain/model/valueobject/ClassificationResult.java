package com.gresk.modules.email.domain.model.valueobject;

import java.util.Objects;

/** Qué tipo de correo es y con cuánta seguridad, de 0 a 1. */
public record ClassificationResult(EmailClassification classification, double confidence, ClassificationSource source) {

    public ClassificationResult {
        Objects.requireNonNull(classification, "classification");
        Objects.requireNonNull(source, "source");
        confidence = Math.clamp(confidence, 0.0, 1.0);
    }

    /** Esta capa no sabe qué es. */
    public static ClassificationResult unknown(ClassificationSource source) {
        return new ClassificationResult(EmailClassification.OTRO, 0.0, source);
    }

    public boolean meetsThreshold(double threshold) {
        return confidence >= threshold;
    }
}
