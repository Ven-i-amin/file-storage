package ru.vsu.file;

import ru.vsu.file.component.exception.handler.ConsoleExceptionHandler;
import ru.vsu.file.console.ConsoleArchiveCli;
import ru.vsu.file.control.console.ConsoleArchiveController;
import ru.vsu.file.repository.ArchiveRepository;
import ru.vsu.file.repository.ArchiveRepositoryInMemory;
import ru.vsu.file.repository.FileStorageRepository;
import ru.vsu.file.repository.FileStorageRepositoryImpl;
import ru.vsu.file.service.ArchiveService;
import ru.vsu.file.service.ArchiveServiceImpl;
import ru.vsu.file.service.ArchiveStorageService;
import ru.vsu.file.service.ArchiveStorageServiceImpl;
import ru.vsu.file.service.StorageService;
import ru.vsu.file.service.StorageServiceImpl;

public class FileStorageJavaApplication {
    public static void main(String[] args) {
        ConsoleArchiveCli cli = createCli();
        cli.run(args);
    }

    private static ConsoleArchiveCli createCli() {
        ArchiveRepository archiveRepository = new ArchiveRepositoryInMemory();
        FileStorageRepository fileStorageRepository = new FileStorageRepositoryImpl("storage");
        ArchiveService archiveService = new ArchiveServiceImpl(archiveRepository);
        StorageService storageService = new StorageServiceImpl(fileStorageRepository);
        ArchiveStorageService archiveStorageService = new ArchiveStorageServiceImpl(archiveService, storageService);
        ConsoleExceptionHandler exceptionHandler = new ConsoleExceptionHandler();
        ConsoleArchiveController controller = new ConsoleArchiveController(archiveStorageService, exceptionHandler);

        return new ConsoleArchiveCli(controller);
    }
}
