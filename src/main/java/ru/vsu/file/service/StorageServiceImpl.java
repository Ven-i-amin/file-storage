package ru.vsu.file.service;

import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.repository.FileStorageRepository;

import java.util.List;

public class StorageServiceImpl implements StorageService {
    private final FileStorageRepository storageRepository;

    public StorageServiceImpl(FileStorageRepository storageRepository) {
        this.storageRepository = storageRepository;
    }

    @Override
    public void createArchive(String archiveName) {
        storageRepository.saveArchive(archiveName);
    }

    @Override
    public void updateArchive(String archiveName, String newArchiveName) {
        storageRepository.updateArchive(archiveName, newArchiveName);
    }

    @Override
    public void removeArchive(String archiveName) {
        storageRepository.removeArchive(archiveName);
    }

    @Override
    public FileDto getFile(String archiveName, String fileName) {
        return storageRepository.findFile(archiveName, fileName);
    }

    @Override
    public List<FileDto> getArchiveFiles(String archiveName) {
        return storageRepository.findArchiveFiles(archiveName);
    }

    @Override
    public void addFile(String archiveName, FileDto file) {
        storageRepository.saveFile(archiveName, file);
    }

    @Override
    public void addFiles(String archiveName, List<FileDto> files) {
        storageRepository.saveArchiveFiles(archiveName, files);
    }

    @Override
    public void removeFile(String archiveName, String fileName) {
        storageRepository.removeFile(archiveName, fileName);
    }
}
