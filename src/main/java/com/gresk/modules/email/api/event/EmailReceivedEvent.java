package com.gresk.modules.email.api.event;

import java.util.UUID;

/** Hay un correo recibido por clasificar: acaba de llegar, o hay que volver a intentarlo. */
public record EmailReceivedEvent(UUID emailId) {}
