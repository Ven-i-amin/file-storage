package ru.vsu.file.service;

import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.model.request.ArchiveCreateRequest;

import java.util.List;

public interface ArchiveStorageService {
    ArchiveDto getArchive(String archiveName);

    List<ArchiveDto> getAllArchives();

    ArchiveDto createArchive(ArchiveCreateRequest archive);

    ArchiveDto updateArchive(String archiveName, String newArchiveName);

    ArchiveDto removeArchive(String archiveName);

    FileDto getFile(String archiveName, String fileName);

    List<FileDto> getFiles(String archiveName);

    ArchiveDto addFile(String archiveName, FileDto file);

    ArchiveDto addFiles(String archiveName, List<FileDto> files);

    ArchiveDto removeFile(String archiveName, String fileName);
}
