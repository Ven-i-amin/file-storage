package ru.vsu.file.model.dto;

import java.time.Instant;
import java.util.List;

public class ArchiveDto {
    private String archiveName;
    private List<String> fileNames;
    private Instant createdAt;

    public ArchiveDto(String archiveName, List<String> fileNames, Instant createdAt) {
        this.archiveName = archiveName;
        this.fileNames = fileNames;
        this.createdAt = createdAt;
    }

    public String getArchiveName() {
        return archiveName;
    }

    public void setArchiveName(String archiveName) {
        this.archiveName = archiveName;
    }

    public List<String> getFileNames() {
        return fileNames;
    }

    public void setFileNames(List<String> fileNames) {
        this.fileNames = fileNames;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ArchiveDto{" +
                "archiveName='" + archiveName + '\'' +
                ", fileNames=" + fileNames +
                ", createdAt=" + createdAt +
                '}';
    }
}
