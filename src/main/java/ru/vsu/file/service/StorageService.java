package ru.vsu.file.service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface StorageService {
    void createArchive(String archiveName);

    void updateArchive(String archiveName, String newArchiveName);

    void removeArchive(String archiveName);

    InputStream getFile(String archiveName, String fileName);

    List<InputStream> getArchiveFiles(String archiveName);

    void addFile(String archiveName, String fileName, InputStream file);

    void addFiles(String archiveName, Map<String, InputStream> files);

    void removeFile(String archiveName, String fileName);
}