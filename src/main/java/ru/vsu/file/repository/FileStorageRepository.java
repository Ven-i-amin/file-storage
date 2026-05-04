package ru.vsu.file.repository;

import ru.vsu.file.model.dto.FileDto;

import java.util.List;

public interface FileStorageRepository {
    void saveArchive(String archiveName);

    void updateArchive(String archiveName, String newArchiveName);

    void removeArchive(String archiveName);

    boolean exists(String archiveName);

    FileDto findFile(String archiveName, String fileName);

    List<FileDto> findArchiveFiles(String archiveName);

    void saveFile(String archiveName, FileDto file);

    void updateFile(String archiveName, FileDto file);

    void saveArchiveFiles(String archiveName, List<FileDto> files);

    void removeFile(String archiveName, String fileName);
}
