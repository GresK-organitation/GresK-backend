package com.gresk.modules.email.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Lo que manda Pub/Sub. {@code message.data} es un JSON en base64 con {@code emailAddress} y {@code historyId}. */
public record PubSubPushRequest(@Valid @NotNull PubSubMessage message, String subscription) {

    public record PubSubMessage(@NotNull String data, String messageId) {}
}
