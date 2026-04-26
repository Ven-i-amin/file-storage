package ru.vsu.file.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.vsu.file.component.exception.handler.ConsoleExceptionHandler;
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

@Configuration
public class ApplicationConfig {
    @Bean
    public ArchiveRepository archiveRepository() {
        return new ArchiveRepositoryInMemory();
    }

    @Bean
    public FileStorageRepository fileStorageRepository() {
        return new FileStorageRepositoryImpl("storage");
    }

    @Bean
    public ArchiveService archiveService(ArchiveRepository archiveRepository) {
        return new ArchiveServiceImpl(archiveRepository);
    }

    @Bean
    public StorageService storageService(FileStorageRepository fileStorageRepository) {
        return new StorageServiceImpl(fileStorageRepository);
    }

    @Bean
    public ArchiveStorageService archiveStorageService(
            ArchiveService archiveService,
            StorageService storageService
    ) {
        return new ArchiveStorageServiceImpl(archiveService, storageService);
    }

    @Bean
    public ConsoleExceptionHandler consoleExceptionHandler() {
        return new ConsoleExceptionHandler();
    }

    @Bean
    public ConsoleArchiveController consoleArchiveController(
            ArchiveStorageService archiveStorageService,
            ConsoleExceptionHandler consoleExceptionHandler
    ) {
        return new ConsoleArchiveController(archiveStorageService, consoleExceptionHandler);
    }
}
