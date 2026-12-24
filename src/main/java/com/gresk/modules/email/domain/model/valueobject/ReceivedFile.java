package com.gresk.modules.email.domain.model.valueobject;

/** Lo que se sabe de un fichero sin abrirlo. {@code partId} es su sitio dentro del correo. */
public record ReceivedFile(String partId, String filename, String mimeType, long sizeBytes, String sha256) {}
