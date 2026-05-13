package ru.vsu.file;

import ru.vsu.file.config.ApplicationType;
import ru.vsu.file.config.RepositoryType;
import ru.vsu.file.console.ConsoleArchiveCli;

public class FileStorageJavaApplication {
    public static void main(String[] args) {
        ConsoleArchiveCli cli = new ApplicationFactory(
                ApplicationType.CONSOLE,
                RepositoryType.IN_MEMORY
        ).createConsoleCli();
        cli.run(args);
    }
}
