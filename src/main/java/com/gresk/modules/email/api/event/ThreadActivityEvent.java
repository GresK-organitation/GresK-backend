package com.gresk.modules.email.api.event;

import java.util.UUID;

/** Un hilo de correos tiene un mensaje nuevo, recibido o enviado. {@code threadId} es el identificador de Gmail. */
public record ThreadActivityEvent(UUID promoterId, String threadId) {}
