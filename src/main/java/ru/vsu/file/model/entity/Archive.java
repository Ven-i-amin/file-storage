package ru.vsu.file.model.entity;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class Archive {
    private Long id;
    private String archiveName;
    private List<String> fileNames;
    private Instant createdAt;

    public Archive(Long id, String archiveName, List<String> fileNames, Instant createdAt) {
        this.id = id;
        this.archiveName = archiveName;
        this.fileNames = fileNames;
        this.createdAt = createdAt;
    }

    public Archive(Archive archive) {
        this.id = archive.id;
        this.archiveName = archive.archiveName;
        this.fileNames = List.copyOf(archive.fileNames);
        this.createdAt = archive.createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
        return "Archive{" +
                "id=" + id +
                ", archiveName='" + archiveName + '\'' +
                ", fileNames=" + fileNames +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Archive archive = (Archive) o;
        return Objects.equals(id, archive.id) && Objects.equals(archiveName, archive.archiveName) && Objects.equals(fileNames, archive.fileNames) && Objects.equals(createdAt, archive.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, archiveName, fileNames, createdAt);
    }
}
