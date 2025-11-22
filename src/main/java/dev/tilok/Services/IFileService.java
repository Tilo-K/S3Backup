package dev.tilok.Services;

import dev.tilok.Entities.FileStream;

import java.util.List;

public interface IFileService {
    List<String> getListOfFiles();

    FileStream getFileStream(String filePath);

    void saveFile(String filePath, FileStream fileStream);

    void deleteFile(String filePath) throws Exception;
}
