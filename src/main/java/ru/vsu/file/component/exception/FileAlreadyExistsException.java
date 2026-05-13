package ru.vsu.file.component.exception;

public class FileAlreadyExistsException extends ExpectedException {
    public FileAlreadyExistsException(String archiveName, String fileName) {
        super("file with name %s in archive %s already exists in memory".formatted(fileName, archiveName));
    }
}
