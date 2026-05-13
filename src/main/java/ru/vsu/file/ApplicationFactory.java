package ru.vsu.file;

import ru.vsu.file.component.exception.handler.ConsoleExceptionHandler;
import ru.vsu.file.config.ApplicationType;
import ru.vsu.file.config.DatabaseConfig;
import ru.vsu.file.config.RepositoryType;
import ru.vsu.file.console.CommandInvoker;
import ru.vsu.file.console.ConsoleArchiveCli;
import ru.vsu.file.console.command.ArchiveCommand;
import ru.vsu.file.console.command.ArchivesCommand;
import ru.vsu.file.console.command.Command;
import ru.vsu.file.console.command.FileCommand;
import ru.vsu.file.console.command.HelpCommand;
import ru.vsu.file.controller.console.ConsoleArchiveController;
import ru.vsu.file.repository.ArchiveRepository;
import ru.vsu.file.repository.ArchiveRepositoryInMemory;
import ru.vsu.file.repository.FileStorageRepository;
import ru.vsu.file.repository.ArchiveRepositoryPostgresql;
import ru.vsu.file.repository.FileStorageRepositoryImpl;
import ru.vsu.file.service.ArchiveService;
import ru.vsu.file.service.ArchiveServiceImpl;
import ru.vsu.file.service.ArchiveStorageService;
import ru.vsu.file.service.ArchiveStorageServiceImpl;
import ru.vsu.file.service.StorageService;
import ru.vsu.file.service.StorageServiceImpl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class ApplicationFactory {
    private final ApplicationType applicationType;
    private final RepositoryType repositoryType;

    public ApplicationFactory(ApplicationType applicationType, RepositoryType repositoryType) {
        this.applicationType = applicationType;
        this.repositoryType = repositoryType;
    }

    public Runnable create() {
        return switch (applicationType) {
            case CONSOLE -> {
                ArchiveRepository archiveRepository = createArchiveRepository();
                FileStorageRepository fileStorageRepository = createFileStorageRepository();

                ArchiveStorageService archiveStorageService = createArchiveStorageService(
                        archiveRepository,
                        fileStorageRepository
                );

                ConsoleArchiveController controller = createConsoleArchiveController(archiveStorageService);

                yield createCli(controller);
            }
            // TODO: implement application
            case APPLICATION -> throw new UnsupportedOperationException("application doesnt exist");
        };
    }

    private Runnable createCli(ConsoleArchiveController controller) {
        CommandInvoker commandInvoker = new CommandInvoker(createCommands(controller));
        ConsoleArchiveCli cli = new ConsoleArchiveCli(commandInvoker);

        return cli::run;
    }

    private ConsoleArchiveController createConsoleArchiveController(ArchiveStorageService archiveStorageService) {
        ConsoleExceptionHandler exceptionHandler = new ConsoleExceptionHandler();

        return new ConsoleArchiveController(archiveStorageService, exceptionHandler);
    }

    private ArchiveStorageService createArchiveStorageService(
            ArchiveRepository archiveRepository,
            FileStorageRepository fileStorageRepository
    ) {
        ArchiveService archiveService = new ArchiveServiceImpl(archiveRepository);
        StorageService storageService = new StorageServiceImpl(fileStorageRepository);

        return new ArchiveStorageServiceImpl(archiveService, storageService);
    }

    private ArchiveRepository createArchiveRepository() {
        return switch (repositoryType) {
            case IN_MEMORY -> new ArchiveRepositoryInMemory();
            case POSTGRE -> {
                DatabaseConfig databaseConfig = DatabaseConfig.load();

                try {
                    Connection connection = DriverManager.getConnection(
                            databaseConfig.getUrl(),
                            databaseConfig.getUser(),
                            databaseConfig.getPassword()
                    );
                    yield new ArchiveRepositoryPostgresql(connection);
                } catch (SQLException e) {
                    throw new IllegalStateException("Cannot connect to database", e);
                }
            }
        };
    }

    private FileStorageRepository createFileStorageRepository() {
        return new FileStorageRepositoryImpl("storage");
    }

    private List<Command> createCommands(ConsoleArchiveController controller) {
        return List.of(
                new HelpCommand(),
                new ArchivesCommand(controller),
                new ArchiveCommand(controller),
                new FileCommand(controller)
        );
    }
}
