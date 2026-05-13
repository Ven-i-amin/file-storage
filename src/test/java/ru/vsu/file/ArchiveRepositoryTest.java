package ru.vsu.file;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.vsu.file.model.entity.Archive;
import ru.vsu.file.repository.ArchiveRepository;
import ru.vsu.file.repository.ArchiveRepositoryInMemory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ArchiveRepositoryTest {
    List<Archive> memory = new ArrayList<>();

    ArchiveRepository archiveRepository = new ArchiveRepositoryInMemory(memory);

    @Test
    @DisplayName("get archive from memory")
    void getArchiveTest() {
        Archive archive = new Archive(
                1L,
                "archive2",
                List.of("file1", "file2"),
                Instant.ofEpochMilli(0)
        );

        memory.add(archive);

        Archive actualArchive = archiveRepository.findById(1L).orElse(null);

        Archive expectedArchive = new Archive(
                1L,
                "archive2",
                List.of("file1", "file2"),
                Instant.ofEpochMilli(0)
        );

        assertThat(actualArchive).isEqualTo(expectedArchive);
    }

    @Test
    @DisplayName("save archive in memory")
    void saveArchiveTest() {
        Archive archive = new Archive(
                null,
                "archive",
                List.of("file"),
                Instant.ofEpochMilli(0L)
        );

        Archive actualArchive = archiveRepository.save(archive);

        actualArchive.setCreatedAt(Instant.ofEpochMilli(0L));

        Archive expectedArchive = new Archive(
                0L,
                "archive",
                List.of("file"),
                Instant.ofEpochMilli(0L)
        );

        assertThat(actualArchive).isEqualTo(expectedArchive);
    }

    @Test
    @DisplayName("add file to archive in memory")
    void addFileToArchiveTest() {
        Archive archive = new Archive(
                10L,
                "archive1",
                List.of("file"),
                Instant.ofEpochMilli(0L)
        );

        memory.add(archive);

        Archive actualArchive = archiveRepository.addFile("archive1", "file2");

        Archive expectedArchive = new Archive(
                10L,
                "archive1",
                List.of("file", "file2"),
                Instant.ofEpochMilli(0L)
        );

        assertThat(actualArchive).isEqualTo(expectedArchive);
    }
}
