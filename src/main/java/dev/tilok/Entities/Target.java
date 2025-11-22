package dev.tilok.Entities;

import dev.tilok.Services.IFileService;
import dev.tilok.Services.LocalFileService;
import dev.tilok.Services.S3FileService;

public class Target {
    public FileConfig from = null;
    public FileConfig to = null;

    private IFileService getFileServiceForConfig(FileConfig cfg) {
        if (cfg.type().equals("local")) {
            var c = new LocalFileConfig(cfg.subfolder());
            return new LocalFileService(c);
        } else if (cfg.type().equals("s3")) {
            var c = new S3Config(cfg.bucketName(), cfg.region(), cfg.subfolder(), cfg.endpoint(), cfg.accessKey(), cfg.secretKey());
            return new S3FileService(c);
        }

        throw new RuntimeException("Invalid target type " + cfg.type());
    }

    public IFileService getFromFileService() {
        return getFileServiceForConfig(from);
    }

    public IFileService getToFileService() {
        return getFileServiceForConfig(to);
    }
}
