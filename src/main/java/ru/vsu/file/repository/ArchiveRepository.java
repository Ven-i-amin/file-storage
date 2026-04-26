package ru.vsu.file.repository;

import org.lang.java.model.entity.Archive;

import java.util.List;
import java.util.Optional;

public interface ArchiveRepository {
    Optional<Archive> findById(Long archiveId);
    Optional<Archive> findByName(String archiveName);
    List<Archive> findAll();

    Archive save(Archive archive);
    Archive delete(String archiveName);

    boolean existByName(String archiveName);
}
