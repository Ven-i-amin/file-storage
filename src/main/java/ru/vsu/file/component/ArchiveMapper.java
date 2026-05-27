package ru.vsu.file.component;

import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.model.entity.Archive;
import ru.vsu.file.model.request.ArchiveCreateRequest;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

public class ArchiveMapper {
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
                archiveDto.files()
                        .stream()
                        .map(FileDto::fileName)
                        .toList(),
                null
        );
    }

    public static Archive toEntity(ResultSet jdbcResult) {
        try {
            return new Archive(
                    jdbcResult.getLong("id"),
                    jdbcResult.getString("archive_name"),
                    Arrays.asList((String[]) jdbcResult.getArray("file_names").getArray()),
                    jdbcResult.getObject("created_at", OffsetDateTime.class).toInstant()
                    );
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
