package com.gresk.modules.email.domain.model.valueobject;

/** Lo que ha contestado la IA y los tokens que ha costado, que cuentan para el límite diario de la promotora. */
public record AiAnswer<T>(T content, long tokens) {}
