package com.spreen.demo.infrastructure.storage;

import com.spreen.demo.application.ports.ImageStorage;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;

/**
 * Stores product images in S3 via LocalStack (docker profile only).
 * Demo credentials hardcoded through properties — not for production.
 */
@Slf4j
@Component
@Profile("docker")
public class S3ImageStorage implements ImageStorage {

    private final S3Client s3Client;
    private final String bucket;
    private final String endpoint;

    public S3ImageStorage(
            @Value("${app.s3.endpoint:http://localhost:4566}") String endpoint,
            @Value("${app.s3.bucket:erp-products-images}") String bucket,
            @Value("${app.s3.region:us-east-1}") String region,
            @Value("${app.s3.access-key:demo}") String accessKey,
            @Value("${app.s3.secret-key:secret}") String secretKey
    ) {
        this.bucket = bucket;
        this.endpoint = endpoint;
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .forcePathStyle(true)
                .build();
        ensureBucket();
    }

    @Override
    public String store(String fileName, byte[] content) {
        String key = "products/" + fileName;
        s3Client.putObject(
                PutObjectRequest.builder().bucket(bucket).key(key).build(),
                RequestBody.fromBytes(content));
        String url = endpoint + "/" + bucket + "/" + key;
        log.info("[S3] image stored at {}", url);
        return url;
    }

    private void ensureBucket() {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
            log.info("[S3] bucket {} created", bucket);
        }
    }

    @PreDestroy
    void close() {
        s3Client.close();
    }
}
