package dev.tilok.Services;

import dev.tilok.Entities.FileStream;
import dev.tilok.Entities.S3Config;
import org.tinylog.Logger;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class S3FileService implements IFileService {

    private final S3Client s3Client;
    private final S3Config s3Config;

    public S3FileService(S3Config s3Config) {
        AwsCredentials credentials = AwsBasicCredentials.create(s3Config.accessKey(), s3Config.secretKey());

        this.s3Config = s3Config;
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(s3Config.endpoint()))
                .region(Region.of(s3Config.region()))
                .credentialsProvider(StaticCredentialsProvider
                        .create(credentials))
                .build();
    }

    @Override
    public List<String> getListOfFiles() {
        var result = new ArrayList<String>();

        var listObjectsV2Request = ListObjectsV2Request.builder()
                .bucket(s3Config.bucketName())
                .prefix(s3Config.subfolder())
                .build();
        var response = s3Client.listObjectsV2(listObjectsV2Request);
        var s3Objects = response.contents();

        for (S3Object s3Object : s3Objects) {
            result.add(s3Object.key());
        }

        return result;
    }

    @Override
    public FileStream getFileStream(String filePath) {
        var resp = s3Client.getObject(req -> req.bucket(s3Config.bucketName()).key(filePath)
                ,ResponseTransformer.toInputStream());

        long length = resp.response().contentLength();
        
        return new FileStream(resp, length);
    }
    
    @Override
    public void saveFile(String filePath, FileStream fileStream) {
        if(filePath.isEmpty()) return;
        
        String target = s3Config.subfolder() + "/" + filePath;
        Logger.info("Saving file {}", target);
        
        s3Client.putObject(request -> 
                request
                        .bucket(s3Config.bucketName())
                        .key(target),
                RequestBody.fromInputStream(fileStream.stream(), fileStream.contentLength()));
    }
    
    @Override
    public void deleteFile(String filePath) throws Exception {
        if(!filePath.startsWith(s3Config.subfolder())) {
            throw new Exception("The file cannot be deleted, because it is not in the configured subfolder");
        }
        
        s3Client.deleteObject(request -> request
                .bucket(s3Config.bucketName())
                .key(filePath));
    }
}
