package ru.vsu.file.repository;

import ru.vsu.file.component.exception.ArchiveAlreadyExistsException;
import ru.vsu.file.component.exception.ArchiveNotFoundException;
import ru.vsu.file.component.exception.FileAlreadyExistsException;
import ru.vsu.file.component.exception.FileNotFoundException;
import ru.vsu.file.model.entity.Archive;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class ArchiveRepositoryInMemory implements ArchiveRepository {
    private long id = 0;
    private final List<Archive> archiveList;

    public ArchiveRepositoryInMemory() {
        archiveList = new ArrayList<>();
    }

    public ArchiveRepositoryInMemory(List<Archive> archiveList) {
        this.archiveList = archiveList;
    }

    @Override
    public Optional<Archive> findById(Long archiveId) {
        Archive foundedArchive = archiveList.stream()
                .filter(archive -> archive.getId().equals(archiveId))
                .findFirst()
                .orElse(null);

        if (foundedArchive == null) {
            return Optional.empty();
        }

        return Optional.of(new Archive(foundedArchive));
    }

    @Override
    public Optional<Archive> findByName(String archiveName) {
        Archive foundedArchive = getArchive(archiveName);

        if (foundedArchive == null) {
            return Optional.empty();
        }

        return Optional.of(new Archive(foundedArchive));
    }

    @Override
    public List<Archive> findAll() {
        return archiveList.stream().map(Archive::new).toList();
    }

    @Override
    public Archive save(Archive archive) {
        if (archive.getId() == null) {
            return create(archive);
        }

        return findById(archive.getId())
                .map(oldArchive -> update(oldArchive, archive))
                .orElse(create(archive));
    }

    private Archive create(Archive archive) {
        if (existByName(archive.getArchiveName())) {
            throw new ArchiveAlreadyExistsException(archive.getArchiveName());
        }

        ensureUniqueFileNames(archive.getArchiveName(), archive.getFileNames());

        Archive newArchive = new Archive(
                nextId(),
                archive.getArchiveName(),
                List.copyOf(archive.getFileNames()),
                Instant.now()
        );

        archiveList.add(newArchive);

        return new Archive(newArchive);
    }

    private Archive update(Archive oldArchive, Archive newArchive) {
        String newName = newArchive.getArchiveName();
        if (!oldArchive.getArchiveName().equals(newName)) {
            if (existByName(newName)) {
                throw new ArchiveAlreadyExistsException(newArchive.getArchiveName());
            }

            oldArchive.setArchiveName(newName);
        }

        oldArchive.setFileNames(List.copyOf(newArchive.getFileNames()));

        return new Archive(oldArchive);
    }


    @Override
    public Archive delete(String archiveName) {
        Archive archive = getArchive(archiveName);

        if (archive == null) {
            throw new ArchiveNotFoundException(archiveName);
        }

        archiveList.remove(archive);

        return archive;
    }

    @Override
    public Archive addFile(String archiveName, String fileName) {
        Archive archive = getArchive(archiveName);

        List<String> fileNames = archive.getFileNames();

        if (fileNames.contains(fileName)) {
            throw new FileAlreadyExistsException(archiveName, fileName);
        }

        List<String> updatedFileList = Stream.concat(
                fileNames.stream(),
                Stream.of(fileName)
        ).toList();

        archive.setFileNames(updatedFileList);

        return new Archive(archive);
    }

    @Override
    public Archive addFiles(String archiveName, List<String> fileNames) {
        Archive archive = getArchive(archiveName);

        List<String> currentFileNames = archive.getFileNames();
        List<String> newFileNames = List.copyOf(fileNames);

        ensureUniqueFileNames(archiveName, newFileNames);

        for (String fileName : newFileNames) {
            if (currentFileNames.contains(fileName)) {
                throw new FileAlreadyExistsException(archiveName, fileName);
            }
        }

        List<String> updatedFileNames = Stream.concat(
                currentFileNames.stream(),
                newFileNames.stream()
        ).toList();

        archive.setFileNames(updatedFileNames);

        return new Archive(archive);
    }

    @Override
    public Archive removeFile(String archiveName, String fileName) {
        Archive archive = getArchive(archiveName);

        List<String> fileNames = archive.getFileNames();

        List<String> updatedFileNames = fileNames.stream()
                .filter(el -> !el.equals(fileName))
                .toList();

        if (updatedFileNames.size() == fileNames.size()) {
            throw new FileNotFoundException(archiveName, fileName);
        }

        archive.setFileNames(
                updatedFileNames
        );

        return new Archive(archive);
    }

    @Override
    public boolean existByName(String archiveName) {
        return archiveList.stream()
                .anyMatch(archive -> archive.getArchiveName().equals(archiveName));
    }

    private long nextId() {
        return id++;
    }

    private Archive getArchive(String archiveName) {
        return archiveList.stream()
                .filter(archive -> archive.getArchiveName().equals(archiveName))
                .findFirst().orElse(null);
    }

    private void ensureUniqueFileNames(String archiveName, List<String> fileNames) {
        for (int index = 0; index < fileNames.size(); index++) {
            String fileName = fileNames.get(index);
            if (fileNames.subList(index + 1, fileNames.size()).contains(fileName)) {
                throw new FileAlreadyExistsException(archiveName, fileName);
            }
        }
    }
}
