package ru.vsu.file.component.exception;

public class ArchiveNotFoundException extends ExpectedException {
    public ArchiveNotFoundException(String archiveName) {
        super("archive with name %s does not exist".formatted(archiveName));
    }
}
