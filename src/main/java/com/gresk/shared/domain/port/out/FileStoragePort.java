package com.gresk.shared.domain.port.out;

import java.time.Duration;
import java.time.Instant;

/**
 * Almacenamiento externo de ficheros (S3 o compatible). El contenido nunca se sirve desde la
 * aplicación: se entrega una URL firmada y temporal para que el navegador lo descargue directamente.
 */
public interface FileStoragePort {

    void put(String key, byte[] content, String contentType);

    /** URL temporal de descarga; el navegador la guarda con {@code downloadFilename}. */
    SignedUrl signedDownloadUrl(String key, String downloadFilename, Duration ttl);

    void delete(String key);

    record SignedUrl(String url, Instant expiresAt) {}
}
