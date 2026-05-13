package ru.vsu.file.util;

import ru.vsu.file.component.exception.CommandArgumentException;
import ru.vsu.file.controller.console.Response;
import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ConsoleCommandSupport {
    private ConsoleCommandSupport() {
    }

    public static void executeSafely(Runnable action) {
        try {
            action.run();
        } catch (CommandArgumentException | UncheckedIOException exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        }
    }

    public static void requireLength(String[] args, int expected, String message) {
        if (args.length < expected) {
            throw new CommandArgumentException(message);
        }
    }

    public static void printArchives(Response<List<ArchiveDto>> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        List<ArchiveDto> archives = response.body();

        if (archives.isEmpty()) {
            System.out.println("Архивы отсутствуют.");
            return;
        }

        archives.forEach(ConsoleCommandSupport::printArchiveDetails);
    }

    public static void printArchive(Response<ArchiveDto> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        printArchiveDetails(response.body());
    }

    public static void printFile(Response<FileDto> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        try (InputStream inputStream = response.body().inputStream()) {
            String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            System.out.println(content);
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось прочитать содержимое файла", exception);
        }
    }

    public static void printFiles(Response<List<FileDto>> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        List<FileDto> files = response.body();

        for (FileDto file : files) {
            try (InputStream inputStream = file.inputStream()) {
                String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                System.out.println(content);
                if (file != files.getLast()) {
                    System.out.println();
                }
            } catch (IOException exception) {
                throw new UncheckedIOException("Не удалось прочитать содержимое файла", exception);
            }
        }
    }

    public static List<FileDto> openFiles(String[] filePaths) {
        List<FileDto> files = new ArrayList<>();

        for (String filePathValue : filePaths) {
            Path filePath = Path.of(filePathValue);
            try {
                files.add(new FileDto(filePath.getFileName().toString(), Files.newInputStream(filePath)));
            } catch (IOException exception) {
                closeFiles(files);
                throw new UncheckedIOException("Не удалось открыть файл %s".formatted(filePath), exception);
            }
        }

        return List.copyOf(files);
    }

    public static void closeFiles(List<FileDto> files) {
        for (FileDto file : files) {
            try {
                file.inputStream().close();
            } catch (IOException ignored) {
            }
        }
    }

    private static void printArchiveDetails(ArchiveDto archive) {
        System.out.println("archiveName: " + archive.getArchiveName());
        System.out.println("createdAt: " + archive.getCreatedAt());
        System.out.println("files: " + archive.getFileNames());
    }
}
