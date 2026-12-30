package com.gresk.shared.domain;

/** Fichero recibido de un cliente, ya leído: nombre original, tipo MIME declarado y contenido. */
public record FileUpload(String filename, String contentType, byte[] content) {

    public FileUpload {
        if (content == null) throw new IllegalArgumentException("El contenido del fichero no puede ser null");
    }

    public long size() {
        return content.length;
    }

    public boolean isEmpty() {
        return content.length == 0;
    }
}
