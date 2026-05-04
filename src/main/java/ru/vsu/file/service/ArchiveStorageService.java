package ru.vsu.file.service;

import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.request.ArchiveCreateRequest;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface ArchiveStorageService {
    ArchiveDto getArchive(String archiveName);

    List<ArchiveDto> getAllArchives();

    ArchiveDto createArchive(ArchiveCreateRequest archive);

    ArchiveDto updateArchive(String archiveName, String newArchiveName);

    ArchiveDto removeArchive(String archiveName);

    InputStream getFile(String archiveName, String fileName);

    List<InputStream> getFiles(String archiveName);

    ArchiveDto addFile(String archiveName, String fileName, InputStream file);

    ArchiveDto addFiles(String archiveName, Map<String, InputStream> files);

    ArchiveDto removeFile(String archiveName, String fileName);
}
