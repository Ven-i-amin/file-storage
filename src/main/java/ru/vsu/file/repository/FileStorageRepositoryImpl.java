package ru.vsu.file.repository;

import ru.vsu.file.component.exception.ArchiveAlreadyExistsException;
import ru.vsu.file.component.exception.ArchiveNotFoundException;
import ru.vsu.file.component.exception.FileAlreadyExistsException;
import ru.vsu.file.component.exception.FileNotFoundException;
import ru.vsu.file.component.exception.InternalServerException;
import ru.vsu.file.model.dto.FileDto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

public class FileStorageRepositoryImpl implements FileStorageRepository {
    private final Path storagePath;

    public FileStorageRepositoryImpl(String storagePath) {
        this.storagePath = Path.of(storagePath);

        if (Files.exists(this.storagePath)) {
            return;
        }

        try {
            Files.createDirectory(this.storagePath);
        } catch (IOException e) {
            throw new InternalServerException("failed to create storage directory %s".formatted(this.storagePath), e);
        }
    }

    @Override
    public void saveArchive(String archiveName) {
        Path directoryPath = storagePath.resolve(archiveName);

        if (Files.exists(directoryPath)) {
            throw new ArchiveAlreadyExistsException(archiveName);
        }

        try {
            Files.createDirectory(directoryPath);
        } catch (IOException e) {
            throw new InternalServerException("failed to create archive %s".formatted(archiveName), e);
        }
    }

    @Override
    public void updateArchive(String archiveName, String newArchiveName) {
        Path directoryPath = storagePath.resolve(archiveName);

        if (!Files.exists(directoryPath)) {
            throw new ArchiveNotFoundException(archiveName);
        }

        Path newDirectoryPath = storagePath.resolve(newArchiveName);

        if (Files.exists(newDirectoryPath)) {
            throw new ArchiveAlreadyExistsException(newArchiveName);
        }

        try {
            Files.move(directoryPath, newDirectoryPath);
        } catch (IOException e) {
            throw new InternalServerException(
                    "failed to rename archive %s to %s".formatted(archiveName, newArchiveName),
                    e
            );
        }
    }

    @Override
    public void removeArchive(String archiveName) {
        Path directoryPath = storagePath.resolve(archiveName);

        try {
            if (!Files.deleteIfExists(directoryPath)) {
                throw new ArchiveNotFoundException(archiveName);
            }
        } catch (IOException e) {
            throw new InternalServerException("failed to remove archive %s".formatted(archiveName), e);
        }
    }

    @Override
    public boolean exists(String archiveName) {
        return Files.exists(storagePath.resolve(archiveName));
    }

    @Override
    public FileDto findFile(String archiveName, String fileName) {
        Path filePath = storagePath.resolve(archiveName).resolve(fileName);

        if (!Files.exists(filePath)) {
            throw new FileNotFoundException(archiveName, fileName);
        }

        try {
            return new FileDto(fileName, Files.newInputStream(filePath));
        } catch (IOException e) {
            throw new InternalServerException(
                    "failed to read file %s from archive %s".formatted(fileName, archiveName),
                    e
            );
        }
    }

    @Override
    public List<FileDto> findArchiveFiles(String archiveName) {
        Path directoryPath = storagePath.resolve(archiveName);

        if (!Files.exists(directoryPath)) {
            throw new ArchiveNotFoundException(archiveName);
        }

        try (Stream<Path> filesPaths = Files.list(directoryPath)) {
            return filesPaths.map(this::findFileInDirectory).toList();
        } catch (IOException e) {
            throw new InternalServerException("failed to read archive %s files".formatted(archiveName), e);
        }
    }

    @Override
    public void saveFile(String archiveName, FileDto file) {
        Path filePath = storagePath.resolve(archiveName).resolve(file.fileName());

        if (Files.exists(filePath)) {
            throw new FileAlreadyExistsException(archiveName, file.fileName());
        }

        try {
            Files.copy(file.inputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new InternalServerException(
                    "failed to save file %s to archive %s".formatted(file.fileName(), archiveName),
                    e
            );
        }
    }

    @Override
    public void updateFile(String archiveName, FileDto file) {
        Path filePath = storagePath.resolve(archiveName).resolve(file.fileName());

        if (!Files.exists(filePath)) {
            throw new FileNotFoundException(archiveName, file.fileName());
        }

        try {
            Files.copy(file.inputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new InternalServerException(
                    "failed to update file %s in archive %s".formatted(file.fileName(), archiveName),
                    e
            );
        }
    }

    @Override
    public void saveArchiveFiles(String archiveName, List<FileDto> files) {
        Path directoryPath = storagePath.resolve(archiveName);

        files.forEach(file -> {
            Path filePath = directoryPath.resolve(file.fileName());

            if (Files.exists(filePath)) {
                throw new FileAlreadyExistsException(archiveName, file.fileName());
            }

            try {
                Files.copy(file.inputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new InternalServerException(
                        "failed to save file %s to archive %s".formatted(file.fileName(), archiveName),
                        e
                );
            }
        });
    }

    @Override
    public void removeFile(String archiveName, String fileName) {
        Path filePath = storagePath.resolve(archiveName).resolve(fileName);

        try {
            if (!Files.deleteIfExists(filePath)) {
                throw new FileNotFoundException(archiveName, fileName);
            }
        } catch (IOException e) {
            throw new InternalServerException(
                    "failed to remove file %s from archive %s".formatted(fileName, archiveName),
                    e
            );
        }
    }

    private FileDto findFileInDirectory(Path filePath) {
        try {
            return new FileDto(filePath.getFileName().toString(), Files.newInputStream(filePath));
        } catch (IOException e) {
            throw new InternalServerException("failed to read file %s".formatted(filePath.getFileName()), e);
        }
    }
}
