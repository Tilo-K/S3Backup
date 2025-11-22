package dev.tilok.Entities;

public record S3Config(
        String bucketName,
        String region,
        String subfolder,
        String endpoint,
        String accessKey,
        String secretKey
) {
}