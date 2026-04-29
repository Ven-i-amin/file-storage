package ru.vsu.file.repository;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface FileStorageRepository {
    void saveArchive(String archiveName);

    void updateArchive(String archiveName, String newArchiveName);

    void removeArchive(String archiveName);

    boolean exists(String archiveName);

    InputStream findFile(String archiveName, String fileName);

    List<InputStream> findArchiveFiles(String archiveName);

    void saveFile(String archiveName, String fileName, InputStream fileStream);

    void updateFile(String archiveName, String fileName, InputStream fileStream);

    void saveArchiveFiles(String archiveName, Map<String, InputStream> files);

    void removeFile(String archiveName, String fileName);
}
