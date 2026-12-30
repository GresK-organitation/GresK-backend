package com.gresk.modules.email.api;

/** Un fichero que se manda en un correo, ya en memoria. */
public record MailAttachment(String filename, String mimeType, byte[] content) {}
