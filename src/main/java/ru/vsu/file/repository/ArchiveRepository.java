package ru.vsu.file.repository;

import ru.vsu.file.model.entity.Archive;

import java.util.List;
import java.util.Optional;

public interface ArchiveRepository {
    Optional<Archive> findById(Long archiveId);

    Optional<Archive> findByName(String archiveName);

    List<Archive> findAll();

    Archive save(Archive archive);

    Archive delete(String archiveName);

    Archive addFile(String archiveName, String fileName);

    Archive addFiles(String archiveName, List<String> fileNames);

    Archive removeFile(String archiveName, String fileName);

    boolean existByName(String archiveName);
}
