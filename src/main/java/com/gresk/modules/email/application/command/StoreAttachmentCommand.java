package com.gresk.modules.email.application.command;

import java.util.UUID;

/** Adjunto ya descargado del proveedor, listo para guardarse. {@code partId} identifica la parte MIME. */
public record StoreAttachmentCommand(
        UUID emailId,
        String partId,
        String filename,
        String mimeType,
        byte[] content
) {}
