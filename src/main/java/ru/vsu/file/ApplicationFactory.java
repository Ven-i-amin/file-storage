package ru.vsu.file;

import ru.vsu.file.component.exception.handler.ConsoleExceptionHandler;
import ru.vsu.file.config.ApplicationType;
import ru.vsu.file.config.RepositoryType;
import ru.vsu.file.console.CommandInvoker;
import ru.vsu.file.console.ConsoleArchiveCli;
import ru.vsu.file.console.command.ArchiveCommand;
import ru.vsu.file.console.command.ArchivesCommand;
import ru.vsu.file.console.command.Command;
import ru.vsu.file.console.command.FileCommand;
import ru.vsu.file.console.command.HelpCommand;
import ru.vsu.file.controller.console.ConsoleArchiveController;
import ru.vsu.file.repository.*;
import ru.vsu.file.service.ArchiveService;
import ru.vsu.file.service.ArchiveServiceImpl;
import ru.vsu.file.service.ArchiveStorageService;
import ru.vsu.file.service.ArchiveStorageServiceImpl;
import ru.vsu.file.service.StorageService;
import ru.vsu.file.service.StorageServiceImpl;

import java.sql.*;
import java.util.List;

public class ApplicationFactory {
    private final ApplicationType applicationType;
    private final RepositoryType repositoryType;

    public ApplicationFactory(ApplicationType applicationType, RepositoryType repositoryType) {
        this.applicationType = applicationType;
        this.repositoryType = repositoryType;
    }

    public Runnable create() {
        return createCli();
    }

    private Runnable createCli() {
        return switch (applicationType) {
            case CONSOLE -> {
                ConsoleArchiveController controller = createConsoleArchiveController();
                CommandInvoker commandInvoker = new CommandInvoker(createCommands(controller));
                ConsoleArchiveCli cli = new ConsoleArchiveCli(commandInvoker);

                yield cli::run;
            }
            // TODO: implement application
            case APPLICATION -> throw new UnsupportedOperationException("application doesnt exist");
        };
    }

    private ConsoleArchiveController createConsoleArchiveController() {
        ArchiveStorageService archiveStorageService = createArchiveStorageService();
        ConsoleExceptionHandler exceptionHandler = new ConsoleExceptionHandler();

        return new ConsoleArchiveController(archiveStorageService, exceptionHandler);
    }

    private ArchiveStorageService createArchiveStorageService() {
        ArchiveService archiveService = new ArchiveServiceImpl(createArchiveRepository());
        StorageService storageService = new StorageServiceImpl(createFileStorageRepository());

        return new ArchiveStorageServiceImpl(archiveService, storageService);
    }

    private ArchiveRepository createArchiveRepository() {
        return switch (repositoryType) {
            case IN_MEMORY -> new ArchiveRepositoryInMemory();
            case POSTGRE -> {
                String url = "jdbc:postgresql://localhost:5432/filedb";

                String user = "postgres";
                String password = "1234";

                try (Connection connection = DriverManager.getConnection(url, user, password)) {
                    yield new ArchiveRepositoryPostgresql(connection);
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                yield null;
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
