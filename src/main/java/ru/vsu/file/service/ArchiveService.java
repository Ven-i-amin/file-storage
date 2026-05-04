package ru.vsu.file.service;

import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.model.request.ArchiveCreateRequest;

import java.util.List;

public interface ArchiveService {
    ArchiveDto getArchive(String archiveName);

    List<ArchiveDto> getAllArchives();

    ArchiveDto createArchive(ArchiveCreateRequest archive);

    ArchiveDto updateArchive(String archiveName, String newArchiveName);

    ArchiveDto removeArchive(String archiveName);

    ArchiveDto addFile(String archiveName, FileDto file);

    ArchiveDto addFiles(String archiveName, List<FileDto> files);

    ArchiveDto removeFile(String archiveName, String fileName);
}
