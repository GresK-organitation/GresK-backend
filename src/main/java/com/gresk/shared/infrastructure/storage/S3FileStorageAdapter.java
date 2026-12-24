package com.gresk.shared.infrastructure.storage;

import com.gresk.shared.domain.port.out.FileStoragePort;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.time.Duration;
import java.time.Instant;

/**
 * Adaptador S3 (AWS S3, MinIO, Cloudflare R2…). Los objetos se guardan cifrados en reposo
 * (SSE-S3) y se descargan con URLs firmadas de vida corta; el bucket debe ser privado.
 */
@Slf4j
@Component
@EnableConfigurationProperties(StorageProperties.class)
public class S3FileStorageAdapter implements FileStoragePort {

    private static final Duration PING_TIMEOUT = Duration.ofSeconds(5);

    private final StorageProperties properties;
    private final S3Client          client;
    private final S3Presigner       presigner;

    public S3FileStorageAdapter(StorageProperties properties) {
        this.properties = properties;
        AwsCredentialsProvider credentials = properties.accessKey().isBlank()
                ? DefaultCredentialsProvider.create()
                : StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(properties.accessKey(), properties.secretKey()));
        Region region = Region.of(properties.region());
        S3Configuration s3Config = S3Configuration.builder()
                .pathStyleAccessEnabled(properties.pathStyle()).build();

        var clientBuilder = S3Client.builder()
                .region(region).credentialsProvider(credentials).serviceConfiguration(s3Config);
        var presignerBuilder = S3Presigner.builder()
                .region(region).credentialsProvider(credentials).serviceConfiguration(s3Config);
        if (!properties.endpoint().isBlank()) {
            URI endpoint = URI.create(properties.endpoint());
            clientBuilder.endpointOverride(endpoint);
            presignerBuilder.endpointOverride(endpoint);
        }
        this.client    = clientBuilder.build();
        this.presigner = presignerBuilder.build();
    }

    @PostConstruct
    void ensureBucket() {
        if (!properties.createBucketIfMissing()) return;
        try {
            client.headBucket(HeadBucketRequest.builder().bucket(properties.bucket()).build());
        } catch (NoSuchBucketException e) {
            client.createBucket(b -> b.bucket(properties.bucket()));
            log.info("Created S3 bucket {}", properties.bucket());
        } catch (Exception e) {
            log.warn("Could not verify S3 bucket {}: {}", properties.bucket(), e.getMessage());
        }
    }

    /** Comprueba que el almacenamiento responde y que el bucket existe, para la salud de la aplicación. */
    public void ping() {
        client.headBucket(HeadBucketRequest.builder().bucket(properties.bucket())
                .overrideConfiguration(config -> config.apiCallTimeout(PING_TIMEOUT)).build());
    }

    @Override
    public void put(String key, byte[] content, String contentType) {
        client.putObject(PutObjectRequest.builder()
                        .bucket(properties.bucket()).key(key)
                        .contentType(contentType)
                        .serverSideEncryption("AES256")
                        .build(),
                RequestBody.fromBytes(content));
    }

    @Override
    public SignedUrl signedDownloadUrl(String key, String downloadFilename, Duration ttl) {
        String encoded = URLEncoder.encode(downloadFilename, StandardCharsets.UTF_8).replace("+", "%20");
        var presigned = presigner.presignGetObject(GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(properties.bucket()).key(key)
                        .responseContentDisposition("attachment; filename*=UTF-8''" + encoded)
                        .build())
                .build());
        return new SignedUrl(presigned.url().toString(), Instant.now().plus(ttl));
    }

    @Override
    public void delete(String key) {
        client.deleteObject(DeleteObjectRequest.builder().bucket(properties.bucket()).key(key).build());
    }
}
