package ru.vsu.file.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class FileStorageRepositoryImpl implements FileStorageRepository {
    public static final String FILE_DOES_NOT_EXIST = "file with name %s in archive %s does not exist in memory";
    public static final String FILE_ALREADY_EXIST = "file with name %s in archive %s already exists in memory";
    public static final String ARCHIVE_ALREADY_EXIST = "archive with name %s already exists in memory";
    public static final String ARCHIVE_DOES_NOT_EXIST = "archive with name %s does not exist in memory";
    private final Path storagePath;

    public FileStorageRepositoryImpl(String storagePath) {
        this.storagePath = Path.of(storagePath);

        if (Files.exists(this.storagePath)) {
            return;
        }

        try {
            Files.createDirectory(this.storagePath);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void saveArchive(String archiveName) {
        Path directoryPath = storagePath.resolve(archiveName);

        if (Files.exists(directoryPath)) {
            throw new IllegalArgumentException(
                    ARCHIVE_ALREADY_EXIST.formatted(archiveName)
            );
        }

        try {
            Files.createDirectory(directoryPath);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void updateArchive(String archiveName, String newArchiveName) {
        Path directoryPath = storagePath.resolve(archiveName);

        if (!Files.exists(directoryPath)) {
            throw new IllegalArgumentException(
                    ARCHIVE_DOES_NOT_EXIST.formatted(archiveName)
            );
        }

        Path newDirectoryPath = storagePath.resolve(newArchiveName);

        if (Files.exists(newDirectoryPath)) {
            throw new IllegalArgumentException(
                    ARCHIVE_ALREADY_EXIST.formatted(newArchiveName)
            );
        }

        try {
            Files.move(directoryPath, newDirectoryPath);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void removeArchive(String archiveName) {
        Path directoryPath = storagePath.resolve(archiveName);

        try {
            if (!Files.deleteIfExists(directoryPath)) {
                throw new IllegalArgumentException(
                        ARCHIVE_DOES_NOT_EXIST.formatted(archiveName)
                );
            }
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public InputStream findFile(String archiveName, String fileName) {
        Path filePath = storagePath.resolve(archiveName).resolve(fileName);

        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException(
                    FILE_DOES_NOT_EXIST.formatted(
                            fileName,
                            archiveName
                    )
            );
        }

        InputStream file;

        try {
            file = Files.newInputStream(filePath);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }

        return file;
    }

    @Override
    public List<InputStream> findArchiveFiles(String archiveName) {
        Path directoryPath = storagePath.resolve(archiveName);

        if (!Files.exists(directoryPath)) {
            throw new IllegalArgumentException(
                    ARCHIVE_ALREADY_EXIST.formatted(archiveName)
            );
        }

        try (Stream<Path> filesPaths = Files.list(directoryPath)) {
            return filesPaths.map(this::findFileInDirectory).toList();
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void saveFile(String archiveName, String fileName, InputStream fileStream) {
        Path filePath = storagePath.resolve(archiveName).resolve(fileName);

        if (Files.exists(filePath)) {
            throw new IllegalArgumentException(
                    FILE_DOES_NOT_EXIST.formatted(
                            fileName,
                            archiveName
                    )
            );
        }

        try {
            Files.copy(fileStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void updateFile(String archiveName, String fileName, InputStream fileStream) {
        Path filePath = storagePath.resolve(archiveName).resolve(fileName);
        try {
            Files.copy(fileStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void saveArchiveFiles(String archiveName, Map<String, InputStream> files) {
        Path directoryPath = storagePath.resolve(archiveName);

        files.forEach((fileName, fileInput) -> {
            Path filePath = directoryPath.resolve(fileName);

            if (Files.exists(filePath)) {
                throw new IllegalArgumentException(
                        FILE_ALREADY_EXIST.formatted(
                                fileName,
                                archiveName
                        )
                );
            }

            try {
                Files.copy(fileInput, filePath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new RuntimeException(e.getMessage());
            }
        });
    }

    @Override
    public void removeFile(String archiveName, String fileName) {
        Path filePath = storagePath.resolve(archiveName).resolve(fileName);

        try {
            if (!Files.deleteIfExists(filePath)) {
                throw new IllegalArgumentException(
                        FILE_DOES_NOT_EXIST.formatted(
                                fileName,
                                archiveName
                        )
                );
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private InputStream findFileInDirectory(Path filePath) {
        try {
            return Files.newInputStream(filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}