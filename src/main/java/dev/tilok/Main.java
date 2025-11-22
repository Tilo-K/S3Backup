package dev.tilok;


import com.fasterxml.jackson.databind.ObjectMapper;
import dev.tilok.Entities.Config;
import dev.tilok.Entities.LocalFileConfig;
import dev.tilok.Entities.S3Config;
import dev.tilok.Entities.Target;
import dev.tilok.Services.IFileService;
import dev.tilok.Services.LocalFileService;
import dev.tilok.Services.S3FileService;
import org.tinylog.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

public class Main {
    static void main() throws IOException {
        Logger.info("#### Starting S3 Backup ####");

        ObjectMapper mapper = new ObjectMapper();
        Config cfg = mapper.readValue(new File("s3-config.json"), Config.class);
        
        for(Target t : cfg.targets()) {
            var from = t.getFromFileService();
            var to = t.getToFileService();

            var result = from.getListOfFiles();

            for(String file : result) {
                Logger.info("Processing file: {}", file);
                try {
                    var stream = from.getFileStream(file);
                    to.saveFile(file, stream);
                } catch (Exception e) {
                    Logger.error(e);
                }
            }
        }
    }
}
