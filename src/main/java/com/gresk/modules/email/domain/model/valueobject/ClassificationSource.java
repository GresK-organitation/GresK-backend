package com.gresk.modules.email.domain.model.valueobject;

/** Quién ha dicho de qué tipo es un correo: unas reglas, el modelo local o Claude. */
public enum ClassificationSource {
    RULES,
    OLLAMA,
    CLAUDE
}
