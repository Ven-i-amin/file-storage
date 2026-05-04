package ru.vsu.file.model.request;

import ru.vsu.file.model.dto.FileDto;

import java.util.List;

public record ArchiveCreateRequest(
        String archiveName,
        List<FileDto> files
) {
    @Override
    public String toString() {
        return "ArchiveCreateRequest{" +
                "archiveName='" + archiveName + '\'' +
                ", files=" + files +
                '}';
    }
}
