package ru.vsu.file.service;

import ru.vsu.file.repository.FileStorageRepository;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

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
    public InputStream getFile(String archiveName, String fileName) {
        return storageRepository.findFile(archiveName, fileName);
    }

    @Override
    public List<InputStream> getArchiveFiles(String archiveName) {
        return storageRepository.findArchiveFiles(archiveName);
    }

    @Override
    public void addFile(String archiveName, String fileName, InputStream file) {
        storageRepository.saveFile(archiveName, fileName, file);
    }

    @Override
    public void addFiles(String archiveName, Map<String, InputStream> files) {
        storageRepository.saveArchiveFiles(archiveName, files);
    }

    @Override
    public void removeFile(String archiveName, String fileName) {
        storageRepository.removeFile(archiveName, fileName);
    }
}
