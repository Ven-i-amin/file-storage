package ru.vsu.file;

import ru.vsu.file.config.ApplicationType;
import ru.vsu.file.config.RepositoryType;

public class FileStorageJavaApplication {
    public static void main(String[] args) {
        ApplicationFactory.create(
                ApplicationType.SPRING,
                RepositoryType.POSTGRE
        ).run();
    }
}
