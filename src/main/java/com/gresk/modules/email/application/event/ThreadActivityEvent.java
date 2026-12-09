package com.gresk.modules.email.application.event;

import java.util.UUID;

/** Un hilo tiene un mensaje nuevo (recibido ya procesado, o enviado por la promotora): hay que refrescar su negociación. */
public record ThreadActivityEvent(UUID promoterId, String threadId) {}
