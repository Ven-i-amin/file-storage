package ru.vsu.file.service;

import org.lang.java.model.dto.ArchiveDto;
import org.lang.java.model.request.ArchiveCreateRequest;

import java.util.List;

public interface ArchiveService {
    ArchiveDto getArchive(String archiveName);

    List<ArchiveDto> getAllArchives();

    ArchiveDto createArchive(ArchiveCreateRequest archive);

    ArchiveDto updateArchive(String archiveName, String newArchiveName);

    ArchiveDto removeArchive(String archiveName);

    ArchiveDto addFile(String archiveName, String fileName);

    ArchiveDto addFiles(String archiveName, List<String> fileNames);

    ArchiveDto removeFile(String archiveName, String fileName);
}
