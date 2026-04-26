package org.lang.java.repository;

import org.lang.java.component.transaction.Transaction;
import org.lang.java.component.exception.ArchiveAlreadyExistsException;
import org.lang.java.component.exception.ArchiveNotFoundException;
import org.lang.java.component.exception.FileAlreadyExistsException;
import org.lang.java.component.exception.FileNotFoundException;
import org.lang.java.component.exception.InternalServerException;
import org.lang.java.component.exception.TransactionAlreadyStartedException;
import org.lang.java.component.exception.TransactionNotStartedException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Stream;

public class FileStorageRepositoryImpl implements FileStorageRepository {
    private static final String MAIN_PATH = "main";
    private static final String TEMP_PATH = "temp";

    private final Path mainStoragePath;
    private final Path tempStoragePath;

    private final ReentrantLock transactionLock = new ReentrantLock(true);
    private final ThreadLocal<Path> transactionContext = new ThreadLocal<>();

    private final Transaction transaction = new Transaction() {
        @Override
        public void start() {
            transactionLock.lock();

            try {
                if (transactionContext.get() != null) {
                    throw new TransactionAlreadyStartedException();
                }

                String transactionId = UUID.randomUUID().toString();
                Path savePath = tempStoragePath.resolve(transactionId);

                Files.createDirectories(savePath);
                copyDirectory(mainStoragePath, savePath);

                transactionContext.set(savePath);
            } catch (IOException | RuntimeException e) {
                transactionLock.unlock();
                throw new InternalServerException(e.getMessage(), e);
            }
        }

        @Override
        public void commit() {
            Path savePath = getTransactionContext();

            try {
                replaceDirectory(savePath, mainStoragePath);
                deleteRecursively(savePath);
            } catch (IOException e) {
                throw new InternalServerException(e.getMessage(), e);
            } finally {
                transactionContext.remove();
                transactionLock.unlock();
            }
        }

        @Override
        public void rollback() {
            Path savePath = getTransactionContext();

            try {
                deleteRecursively(savePath);
            } catch (IOException e) {
                throw new InternalServerException(e.getMessage(), e);
            } finally {
                transactionContext.remove();
                transactionLock.unlock();
            }
        }

        private Path getTransactionContext() {
            Path context = transactionContext.get();

            if (context == null) {
                throw new TransactionNotStartedException();
            }

            return context;
        }

        private void replaceDirectory(Path sourcePath, Path targetPath) {
            clearDirectory(targetPath);
            copyDirectory(sourcePath, targetPath);
        }

        private void copyDirectory(Path sourcePath, Path targetPath) {
            try (Stream<Path> sourcePaths = Files.walk(sourcePath)) {
                sourcePaths.forEach(path -> {
                    Path relativePath = sourcePath.relativize(path);
                    Path target = targetPath.resolve(relativePath);

                    try {
                        if (Files.isDirectory(path)) {
                            Files.createDirectories(target);
                        } else {
                            Files.createDirectories(target.getParent());
                            Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
                        }
                    } catch (IOException e) {
                        throw new InternalServerException(e.getMessage(), e);
                    }
                });
            } catch (IOException e) {
                throw new InternalServerException(e.getMessage(), e);
            }
        }

        private void clearDirectory(Path directoryPath) {
            try {
                Files.createDirectories(directoryPath);
                deleteDirectoryContent(directoryPath);
            } catch (IOException e) {
                throw new InternalServerException(e.getMessage(), e);
            }
        }
    };

    public FileStorageRepositoryImpl(String storagePath) {
        Path storage = Path.of(storagePath);

        mainStoragePath = storage.resolve(MAIN_PATH);
        tempStoragePath = storage.resolve(TEMP_PATH);

        try {
            Files.createDirectories(storage);
            Files.createDirectories(mainStoragePath);
            Files.createDirectories(tempStoragePath);
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public void saveArchive(String archiveName) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();
            Path archivePath = savePath.resolve(archiveName);

            if (contains(savePath, archiveName)) {
                throw new ArchiveAlreadyExistsException(archiveName);
            }

            Files.createDirectory(archivePath);
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }

    }

    @Override
    public void updateArchive(String archiveName, String newArchiveName) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();
            Path archivePath = savePath.resolve(archiveName);

            if (!contains(savePath, archiveName)) {
                throw new ArchiveNotFoundException(archiveName);
            }

            if (contains(savePath, newArchiveName)) {
                throw new ArchiveAlreadyExistsException(newArchiveName);
            }

            Files.move(archivePath, savePath.resolve(newArchiveName));
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }

    }

    @Override
    public void removeArchive(String archiveName) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();

            if (!contains(savePath, archiveName)) {
                throw new ArchiveNotFoundException(archiveName);
            }

            Path archivePath = savePath.resolve(archiveName);

            deleteRecursively(archivePath);
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }

    }

    @Override
    public InputStream findFile(String archiveName, String fileName) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();

            if (!contains(savePath, archiveName, fileName)) {
                throw new FileNotFoundException(archiveName, fileName);
            }

            Path filePath = resolve(savePath, archiveName, fileName);

            return Files.newInputStream(filePath);
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }
    }

    @Override
    public List<InputStream> findArchiveFiles(String archiveName) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();

            if (!contains(savePath, archiveName)) {
                throw new ArchiveNotFoundException(archiveName);
            }

            Path archivePath = savePath.resolve(archiveName);

            try (DirectoryStream<Path> filesPaths = Files.newDirectoryStream(archivePath)) {
                List<InputStream> files = new ArrayList<>();

                for (Path filePath : filesPaths) {
                    files.add(Files.newInputStream(filePath));
                }

                return files;
            }
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }
    }

    @Override
    public void saveFile(String archiveName, String fileName, InputStream fileStream) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();

            if (!contains(savePath, archiveName)) {
                throw new ArchiveNotFoundException(archiveName);
            }

            if (contains(savePath, archiveName, fileName)) {
                throw new FileAlreadyExistsException(archiveName, fileName);
            }

            Path filePath = resolve(savePath, archiveName, fileName);

            Files.copy(fileStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }

    }

    @Override
    public void updateFile(String archiveName, String fileName, InputStream fileStream) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();

            if (!contains(savePath, archiveName, fileName)) {
                throw new FileNotFoundException(archiveName, fileName);
            }

            Path filePath = resolve(savePath, archiveName, fileName);

            Files.copy(fileStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }
    }

    @Override
    public void saveArchiveFiles(String archiveName, Map<String, InputStream> files) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();

            if (!contains(savePath, archiveName)) {
                throw new ArchiveNotFoundException(archiveName);
            }

            Path archivePath = savePath.resolve(archiveName);

            for (Map.Entry<String, InputStream> file : files.entrySet()) {
                String fileName = file.getKey();
                InputStream fileInput = file.getValue();

                Files.copy(
                        fileInput,
                        archivePath.resolve(fileName),
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }

    }

    @Override
    public void removeFile(String archiveName, String fileName) {
        transactionLock.lock();

        try {
            Path savePath = getSavePath();

            if (!contains(savePath, archiveName, fileName)) {
                throw new FileNotFoundException(archiveName, fileName);
            }

            Path filePath = resolve(savePath, archiveName, fileName);

            Files.delete(filePath);
        } catch (IOException e) {
            throw new InternalServerException(e.getMessage(), e);
        } finally {
            transactionLock.unlock();
        }

    }

    @Override
    public Transaction getTransaction() {
        return transaction;
    }

    private Path getSavePath() {
        Path context = transactionContext.get();

        if (context != null) {
            return context;
        }

        return mainStoragePath;
    }

    private boolean contains(Path rootPath, String fileName, String... nextNames) {
        return Files.exists(resolve(rootPath, fileName, nextNames));
    }

    private Path resolve(Path rootPath, String fileName, String... nextNames) {
        Path resolvedPath = rootPath.resolve(fileName);

        for (String nextName : nextNames) {
            resolvedPath = resolvedPath.resolve(nextName);
        }

        return resolvedPath;
    }

    private void deleteRecursively(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }

        if (Files.isDirectory(path)) {
            deleteDirectoryContent(path);
        }

        Files.deleteIfExists(path);
    }

    private void deleteDirectoryContent(Path directoryPath) throws IOException {
        try (Stream<Path> directoryContent = Files.walk(directoryPath)) {
            directoryContent
                    .filter(path -> !path.equals(directoryPath))
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new InternalServerException(e.getMessage(), e);
                        }
                    });
        }
    }
}
