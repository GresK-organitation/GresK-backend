package com.gresk.modules.email.domain.model.valueobject;

/** Una etiqueta que la promotora ha creado en su Gmail. El id no cambia aunque la renombre. */
public record MailLabel(String id, String name) {}
