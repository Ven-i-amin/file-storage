package ru.vsu.file.component.exception;

public class ArchiveAlreadyExistsException extends ExpectedException {
    public ArchiveAlreadyExistsException(String archiveName) {
        super("archive with name %s already exist".formatted(archiveName));
    }
}
