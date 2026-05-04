package ru.vsu.file.service;

import ru.vsu.file.model.dto.FileDto;

import java.util.List;

public interface StorageService {
    void createArchive(String archiveName);

    void updateArchive(String archiveName, String newArchiveName);

    void removeArchive(String archiveName);

    FileDto getFile(String archiveName, String fileName);

    List<FileDto> getArchiveFiles(String archiveName);

    void addFile(String archiveName, FileDto file);

    void addFiles(String archiveName, List<FileDto> files);

    void removeFile(String archiveName, String fileName);
}
