package ru.vsu.file;

import ru.vsu.file.config.ApplicationType;
import ru.vsu.file.config.RepositoryType;

public class FileStorageJavaApplication {
    public static void main(String[] args) {
        Runnable cli = new ApplicationFactory(
                ApplicationType.CONSOLE,
                RepositoryType.IN_MEMORY
        ).create();
        cli.run();
    }
}
