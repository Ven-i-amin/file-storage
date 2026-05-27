package ru.vsu.file.service;

import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.model.request.ArchiveCreateRequest;

import java.util.List;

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
    public ArchiveDto addFile(String archiveName, FileDto file) {
        ArchiveDto archive = archiveService.addFile(archiveName, file);

        storageService.addFile(archiveName, file);

        return archive;
    }

    @Override
    public ArchiveDto addFiles(String archiveName, List<FileDto> files) {
        ArchiveDto archive = archiveService.addFiles(archiveName, files);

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
        storageService.addFiles(archive.archiveName(), archive.files());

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
    public FileDto getFile(String archiveName, String fileName) {
        return storageService.getFile(archiveName, fileName);
    }

    @Override
    public List<FileDto> getFiles(String archiveName) {
        return storageService.getArchiveFiles(archiveName);
    }
}
