package ru.vsu.file;

import jakarta.servlet.MultipartConfigElement;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;
import ru.vsu.file.component.exception.handler.ConsoleExceptionHandler;
import ru.vsu.file.config.ApplicationConfig;
import ru.vsu.file.config.ApplicationType;
import ru.vsu.file.config.WebConfig;
import ru.vsu.file.config.RepositoryType;
import ru.vsu.file.console.CommandInvoker;
import ru.vsu.file.console.ConsoleArchiveCli;
import ru.vsu.file.console.command.ArchiveCommand;
import ru.vsu.file.console.command.ArchivesCommand;
import ru.vsu.file.console.command.Command;
import ru.vsu.file.console.command.FileCommand;
import ru.vsu.file.console.command.HelpCommand;
import ru.vsu.file.controller.console.ConsoleArchiveController;
import ru.vsu.file.controller.spring.ArchiveController;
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
    public static Runnable create(ApplicationType applicationType, RepositoryType repositoryType) {
        ArchiveRepository archiveRepository = createArchiveRepository(repositoryType);
        FileStorageRepository fileStorageRepository = createFileStorageRepository();

        ArchiveStorageService archiveStorageService = createArchiveStorageService(
                archiveRepository,
                fileStorageRepository
        );

        return switch (applicationType) {
            case CONSOLE -> createConsoleApplication(
                    createConsoleArchiveController(archiveStorageService)
            );
            case SPRING -> createSpringApplication(
                    createArchiveController(archiveStorageService)
            );
        };
    }

    private static Runnable createConsoleApplication(ConsoleArchiveController controller) {
        CommandInvoker commandInvoker = new CommandInvoker(createCommands(controller));
        ConsoleArchiveCli cli = new ConsoleArchiveCli(commandInvoker);

        return cli::run;
    }

    private static Runnable createSpringApplication(ArchiveController controller) {
        return () -> {
            AnnotationConfigWebApplicationContext annotationConfig = new AnnotationConfigWebApplicationContext();

            annotationConfig.register(WebConfig.class);
            annotationConfig.addBeanFactoryPostProcessor(bf ->
                    bf.registerSingleton("archiveController", controller)
            );

            DispatcherServlet dispatcherServlet = new DispatcherServlet(annotationConfig);

            Tomcat tomcat = new Tomcat();
            tomcat.setPort(ApplicationConfig.loadServerPort());
            tomcat.getConnector();

            Context tomcatContext = tomcat.addContext("", null);
            tomcatContext.setAllowCasualMultipartParsing(true);
            Wrapper wrapper = Tomcat.addServlet(tomcatContext, "dispatcher", dispatcherServlet);
            wrapper.setMultipartConfigElement(new MultipartConfigElement("", -1L, -1L, 0));
            tomcatContext.addServletMappingDecoded("/*", "dispatcher");

            try {
                tomcat.start();
                tomcat.getServer().await();
            } catch (LifecycleException e) {
                throw new RuntimeException(e);
            }
        };
    }

    private static ConsoleArchiveController createConsoleArchiveController(ArchiveStorageService archiveStorageService) {
        ConsoleExceptionHandler exceptionHandler = new ConsoleExceptionHandler();

        return new ConsoleArchiveController(archiveStorageService, exceptionHandler);
    }

    private static ArchiveController createArchiveController(ArchiveStorageService archiveStorageService) {
        return new ArchiveController(archiveStorageService);
    }

    private static ArchiveStorageService createArchiveStorageService(
            ArchiveRepository archiveRepository,
            FileStorageRepository fileStorageRepository
    ) {
        ArchiveService archiveService = new ArchiveServiceImpl(archiveRepository);
        StorageService storageService = new StorageServiceImpl(fileStorageRepository);

        return new ArchiveStorageServiceImpl(archiveService, storageService);
    }

    private static ArchiveRepository createArchiveRepository(RepositoryType repositoryType) {
        return switch (repositoryType) {
            case IN_MEMORY -> new ArchiveRepositoryInMemory();
            case POSTGRE -> {
                ApplicationConfig applicationConfig = ApplicationConfig.load();

                try {
                    Connection connection = DriverManager.getConnection(
                            applicationConfig.getUrl(),
                            applicationConfig.getUser(),
                            applicationConfig.getPassword()
                    );
                    yield new ArchiveRepositoryPostgresql(connection);
                } catch (SQLException e) {
                    throw new IllegalStateException("Cannot connect to database", e);
                }
            }
        };
    }

    private static FileStorageRepository createFileStorageRepository() {
        return new FileStorageRepositoryImpl("storage");
    }

    private static List<Command> createCommands(ConsoleArchiveController controller) {
        return List.of(
                new HelpCommand(),
                new ArchivesCommand(controller),
                new ArchiveCommand(controller),
                new FileCommand(controller)
        );
    }
}
