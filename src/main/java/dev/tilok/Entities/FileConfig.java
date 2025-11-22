package dev.tilok.Entities;

public record FileConfig(
        String type,
        String bucketName,
        String region,
        String subfolder,
        String endpoint,
        String accessKey,
        String secretKey
) {
}
