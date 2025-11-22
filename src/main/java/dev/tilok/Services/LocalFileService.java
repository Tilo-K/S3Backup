package dev.tilok.Services;

import com.sun.source.tree.VariableTree;
import dev.tilok.Entities.FileStream;
import dev.tilok.Entities.LocalFileConfig;

import java.io.*;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

public class LocalFileService implements IFileService {
    private final LocalFileConfig localFileConfig;
    
    public LocalFileService(LocalFileConfig localFileConfig) {
        this.localFileConfig = localFileConfig;
    }
    
    public List<String> getListOfFiles() {
        var dir = new File(this.localFileConfig.folder());
        if(!dir.exists() || !dir.isDirectory()) {
            throw new RuntimeException(String.format("%s is not a directory", this.localFileConfig.folder()));
        }
        
        var result = new ArrayList<String>();

        var stack = new Stack<File>();
        stack.push(dir);
        
        while(!stack.isEmpty()) {
            var d = stack.pop();
            var files  = d.listFiles();
            if(files == null) continue;
            
            for(var file : files) {
                if(file.isDirectory()) {
                    stack.push(file);
                    continue;
                }

                result.add(file.getAbsolutePath());
            }
        }
        return result;
    }

    public FileStream getFileStream(String filePath) {
        var file = new File(filePath);
        var contentLength = file.length();
        
        try {
            var stream = new FileInputStream(file);
            return new FileStream(stream, contentLength);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void saveFile(String filePath, FileStream fileStream) {
        if(!filePath.startsWith(this.localFileConfig.folder())) {
            filePath = Paths.get(this.localFileConfig.folder(), filePath).toString();
        }
        
        var newFile = new File(filePath);
        try {
            newFile.getParentFile().mkdirs();
            if(!newFile.exists())
                newFile.createNewFile();

            var stream = new FileOutputStream(newFile);
            fileStream.stream().transferTo(stream);
            
            stream.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteFile(String filePath) throws Exception {
        var fileToDelete = new File(filePath);
        var success = fileToDelete.delete();
        
        if (!success) {
            throw new Exception("File delete failed");
        }
    }
}
