package ru.vsu.file.component.exception;

public class FileNotFoundException extends ExpectedException {
    public FileNotFoundException(String archiveName, String fileName) {
        super("file with name %s in archive %s does not exist in memory".formatted(fileName, archiveName));
    }
}
