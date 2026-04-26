package ru.vsu.file.repository;

import ru.vsu.file.model.entity.Archive;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ArchiveRepositoryInMemory implements ArchiveRepository {
    private long id = 0;
    private final List<Archive> archiveList = new ArrayList<>();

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
        Archive foundedArchive = archiveList.stream()
                .filter(archive -> archive.getArchiveName().equals(archiveName))
                .findFirst()
                .orElse(null);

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
            throw new IllegalArgumentException(
                    "archive with name %s already exist".formatted(
                            archive.getArchiveName()
                    )
            );
        }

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
                throw new IllegalArgumentException(
                        "archive with name %s already exist".formatted(newArchive.getArchiveName())
                );
            }

            oldArchive.setArchiveName(newName);
        }

        oldArchive.setFileNames(List.copyOf(newArchive.getFileNames()));

        return new Archive(oldArchive);
    }


    @Override
    public Archive delete(String archiveName) {
        Archive archive = findByName(archiveName).orElseThrow(
                () -> new IllegalArgumentException("this archive does not exist")
        );

        archiveList.remove(archive);

        return archive;
    }

    @Override
    public boolean existByName(String archiveName) {
        return archiveList.stream()
                .anyMatch(archive -> archive.getArchiveName().equals(archiveName));
    }

    private long nextId() {
        return id++;
    }
}