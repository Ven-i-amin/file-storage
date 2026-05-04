package ru.vsu.file.service;

import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.request.ArchiveCreateRequest;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public class ArchiveStorageServiceImpl implements ArchiveStorageService {
    private final ArchiveService archiveService;
    private final StorageService storageService;

    public ArchiveStorageServiceImpl(
            ArchiveService archiveService,
            StorageService storageService
    ) {
        this.archiveService = archiveService;
        this.storageService = storageService;
    }

    @Override
    public ArchiveDto getArchive(String archiveName) {
        return archiveService.getArchive(archiveName);
    }

    @Override
    public List<ArchiveDto> getAllArchives() {
        return archiveService.getAllArchives();
    }

    @Override
    public ArchiveDto addFile(String archiveName, String fileName, InputStream file) {
        ArchiveDto archive = archiveService.addFile(archiveName, fileName);

        storageService.addFile(archiveName, fileName, file);

        return archive;
    }

    @Override
    public ArchiveDto addFiles(String archiveName, Map<String, InputStream> files) {
        ArchiveDto archive = archiveService.addFiles(archiveName, files.keySet().stream().toList());

        storageService.addFiles(archiveName, files);

        return archive;
    }

    @Override
    public ArchiveDto removeFile(String archiveName, String fileName) {
        ArchiveDto archive = archiveService.removeFile(archiveName, fileName);

        storageService.removeFile(archiveName, fileName);

        return archive;
    }

    @Override
    public ArchiveDto createArchive(ArchiveCreateRequest archive) {
        ArchiveDto createdArchive = archiveService.createArchive(archive);

        storageService.createArchive(archive.archiveName());
        storageService.addFiles(archive.archiveName(), archive.fileNames());

        return createdArchive;
    }

    @Override
    public ArchiveDto updateArchive(String archiveName, String newArchiveName) {
        ArchiveDto updatedArchive = archiveService.updateArchive(archiveName, newArchiveName);

        storageService.updateArchive(archiveName, newArchiveName);

        return updatedArchive;
    }

    @Override
    public ArchiveDto removeArchive(String archiveName) {
        ArchiveDto deletedArchive = archiveService.removeArchive(archiveName);

        storageService.removeArchive(archiveName);

        return deletedArchive;
    }

    @Override
    public InputStream getFile(String archiveName, String fileName) {
        return storageService.getFile(archiveName, fileName);
    }

    @Override
    public List<InputStream> getFiles(String archiveName) {
        return storageService.getArchiveFiles(archiveName);
    }
}
