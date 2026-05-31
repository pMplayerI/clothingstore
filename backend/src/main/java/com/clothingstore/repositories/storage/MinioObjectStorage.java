package com.clothingstore.repositories.storage;

import com.clothingstore.repositories.storage.ObjectStorage;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class MinioObjectStorage implements ObjectStorage {

    private final MinioClient minioClient;
    private final String bucket;
    private final String publicEndpoint;

    public MinioObjectStorage(
            @Value("${app.minio.endpoint}") String endpoint,
            @Value("${app.minio.access-key}") String accessKey,
            @Value("${app.minio.secret-key}") String secretKey,
            @Value("${app.minio.bucket}") String bucket,
            @Value("${app.minio.public-endpoint:http://localhost:9000}") String publicEndpoint
    ) {
        this.minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        this.bucket = bucket;
        this.publicEndpoint = publicEndpoint;
    }

    @Override
    public void ensureBucket() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(bucket)
                    .config(publicReadPolicy())
                    .build());
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot ensure MinIO bucket", exception);
        }
    }

    private String publicReadPolicy() {
        return """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": {"AWS": ["*"]},
                      "Action": ["s3:GetObject"],
                      "Resource": ["arn:aws:s3:::%s/*"]
                    }
                  ]
                }
                """.formatted(bucket);
    }

    @Override
    public String upload(Path source, String objectKey, String contentType) {
        try (InputStream stream = Files.newInputStream(source)) {
            return upload(stream, Files.size(source), objectKey, contentType);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read product image", exception);
        }
    }

    @Override
    public String upload(InputStream source, long size, String objectKey, String contentType) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .stream(source, size, -1)
                    .contentType(contentType)
                    .build());
            return publicEndpoint + "/" + bucket + "/" + objectKey;
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot upload product image", exception);
        }
    }

    @Override
    public void delete(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            return;
        }

        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .build());
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot delete product image", exception);
        }
    }
}
