package com.gresk.shared.infrastructure.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Configuración del almacenamiento S3 (gresk.storage.s3.*). Con endpoint propio sirve para MinIO/R2. */
@ConfigurationProperties(prefix = "gresk.storage.s3")
public record StorageProperties(
        @DefaultValue("gresk-attachments") String bucket,
        @DefaultValue("eu-west-1") String region,
        /** Vacío = AWS S3. Para MinIO en local: http://localhost:9000 */
        @DefaultValue("") String endpoint,
        /** Vacío = cadena de credenciales por defecto de AWS (rol de la instancia, variables de entorno…). */
        @DefaultValue("") String accessKey,
        @DefaultValue("") String secretKey,
        /** MinIO y otros compatibles requieren path-style. */
        @DefaultValue("false") boolean pathStyle,
        /** Crea el bucket al arrancar si no existe (cómodo en local; en producción lo crea infraestructura). */
        @DefaultValue("false") boolean createBucketIfMissing
) {}
