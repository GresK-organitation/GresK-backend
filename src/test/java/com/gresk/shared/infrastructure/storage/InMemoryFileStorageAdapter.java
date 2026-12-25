package com.gresk.shared.infrastructure.storage;

import com.gresk.shared.domain.port.out.FileStoragePort;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Almacenamiento en memoria para los tests de integración (perfil test): sin S3 real. */
@Component
@Primary
@Profile("test")
public class InMemoryFileStorageAdapter implements FileStoragePort {

    public final Map<String, byte[]> objects = new ConcurrentHashMap<>();

    @Override
    public void put(String key, byte[] content, String contentType) {
        objects.put(key, content);
    }

    @Override
    public SignedUrl signedDownloadUrl(String key, String downloadFilename, Duration ttl) {
        if (!objects.containsKey(key)) throw new IllegalStateException("missing object " + key);
        return new SignedUrl("https://storage.test/" + key + "?filename=" + downloadFilename, Instant.now().plus(ttl));
    }

    @Override
    public void delete(String key) {
        objects.remove(key);
    }
}
