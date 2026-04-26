package ru.vsu.file.model.request;

import java.io.InputStream;
import java.util.Map;

public record ArchiveCreateRequest(
        String archiveName,
        Map<String, InputStream> fileNames
) {
    @Override
    public String toString() {
        return "ArchiveCreateRequest{" +
                "archiveName='" + archiveName + '\'' +
                ", fileNames=" + fileNames +
                '}';
    }
}
