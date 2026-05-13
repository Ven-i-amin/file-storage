package ru.vsu.file.component.exception;

public class ArchiveAlreadyExistsException extends RuntimeException {
    public ArchiveAlreadyExistsException(String archiveName) {
        super("archive with name %s already exist".formatted(archiveName));
    }
}
