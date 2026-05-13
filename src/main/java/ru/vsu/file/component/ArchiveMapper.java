package ru.vsu.file.component;

import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.model.entity.Archive;
import ru.vsu.file.model.request.ArchiveCreateRequest;

import java.util.List;

public class ArchiveMapper {
    private ArchiveMapper() {
        /* This utility class should not be instantiated */
        }

    public static ArchiveDto toDto(Archive archive) {
        return new ArchiveDto(
                archive.getArchiveName(),
                List.copyOf(archive.getFileNames()),
                archive.getCreatedAt()
        );
    }

    public static Archive toEntity(ArchiveDto archiveDto) {
        return new Archive(
                null,
                archiveDto.getArchiveName(),
                archiveDto.getFileNames(),
                archiveDto.getCreatedAt()
        );
    }

    public static Archive toEntity(ArchiveCreateRequest archiveDto) {
        return new Archive(
                null,
                archiveDto.archiveName(),
                archiveDto.files().stream()
                        .map(FileDto::fileName)
                        .toList(),
                null
        );
    }
}
