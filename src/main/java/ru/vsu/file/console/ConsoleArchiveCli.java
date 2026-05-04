package ru.vsu.file.console;

import ru.vsu.file.control.console.ConsoleArchiveController;
import ru.vsu.file.control.console.Response;
import ru.vsu.file.model.dto.ArchiveDto;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleArchiveCli {
    private static final String PROMPT = "> ";

    private final ConsoleArchiveController controller;

    public ConsoleArchiveCli(ConsoleArchiveController controller) {
        this.controller = controller;
    }

    public void run(String... args) {
        printWelcome();

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            do {
                System.out.print(PROMPT);

                if (!scanner.hasNextLine()) {
                    break;
                }

                String line = scanner.nextLine().trim();

                if (line.isEmpty()) {
                    continue;
                }

                if (isExit(line)) {
                    System.out.println("Завершение работы.");
                    break;
                }

                execute(line);
            } while (true);
        }
    }

    private void execute(String line) {
        String[] parts = line.split("\\s+");
        String command = parts[0];

        try {
            switch (command) {
                case "help" -> printHelp();
                case "archives" -> printArchives(controller.getAllArchives());
                case "archive" -> executeArchiveCommand(parts);
                case "file" -> executeFileCommand(parts);
                default -> System.out.println("Неизвестная команда. Введите help.");
            }
        } catch (IllegalArgumentException | UncheckedIOException exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        }
    }

    private void executeArchiveCommand(String[] parts) {
        requireLength(parts, 2, "Недостаточно аргументов для archive");

        switch (parts[1]) {
            case "get" -> {
                requireLength(parts, 3, "Использование: archive get <archiveName>");
                printArchive(controller.getArchive(parts[2]));
            }
            case "create" -> {
                requireLength(parts, 3, "Использование: archive create <archiveName> [filePath...]");
                Map<String, InputStream> files = openFiles(Arrays.copyOfRange(parts, 3, parts.length));
                try {
                    printArchive(controller.createArchive(parts[2], files));
                } finally {
                    closeFiles(files);
                }
            }
            case "rename" -> {
                requireLength(parts, 4, "Использование: archive rename <archiveName> <newArchiveName>");
                printArchive(controller.updateArchive(parts[2], parts[3]));
            }
            case "delete" -> {
                requireLength(parts, 3, "Использование: archive delete <archiveName>");
                printArchive(controller.removeArchive(parts[2]));
            }
            default -> System.out.println("Неизвестная подкоманда archive. Введите help.");
        }
    }

    private void executeFileCommand(String[] parts) {
        requireLength(parts, 2, "Недостаточно аргументов для file");

        switch (parts[1]) {
            case "get" -> {
                requireLength(parts, 4, "Использование: file get <archiveName> <fileName>");
                printFile(controller.getFile(parts[2], parts[3]));
            }
            case "get-files" -> {
                requireLength(parts, 3, "Использование: file get-files <archiveName>");
                printFiles(controller.getFiles(parts[2]));
            }
            case "add" -> {
                requireLength(parts, 4, "Использование: file add <archiveName> <filePath>");
                Path filePath = Path.of(parts[3]);
                try (InputStream inputStream = Files.newInputStream(filePath)) {
                    printArchive(controller.addFile(parts[2], filePath.getFileName().toString(), inputStream));
                } catch (IOException exception) {
                    throw new UncheckedIOException("Не удалось открыть файл %s".formatted(filePath), exception);
                }
            }
            case "add-many" -> {
                requireLength(parts, 4, "Использование: file add-many <archiveName> <filePath...>");
                Map<String, InputStream> files = openFiles(Arrays.copyOfRange(parts, 3, parts.length));
                try {
                    printArchive(controller.addFiles(parts[2], files));
                } finally {
                    closeFiles(files);
                }
            }
            case "remove" -> {
                requireLength(parts, 4, "Использование: file remove <archiveName> <fileName>");
                printArchive(controller.removeFile(parts[2], parts[3]));
            }
            default -> System.out.println("Неизвестная подкоманда file. Введите help.");
        }
    }

    private void printArchives(Response<List<ArchiveDto>> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        List<ArchiveDto> archives = response.body();

        if (archives.isEmpty()) {
            System.out.println("Архивы отсутствуют.");
            return;
        }

        archives.forEach(this::printArchiveDetails);
    }

    private void printArchive(Response<ArchiveDto> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        printArchiveDetails(response.body());
    }

    private void printFile(Response<InputStream> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        try (InputStream inputStream = response.body()) {
            String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            System.out.println(content);
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось прочитать содержимое файла", exception);
        }
    }

    private void printFiles(Response<List<InputStream>> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        List<InputStream> inputStreams = response.body();

        for (int index = 0; index < inputStreams.size(); index++) {
            try (InputStream inputStream = inputStreams.get(index)) {
                String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                System.out.println(content);
                if (index < inputStreams.size() - 1) {
                    System.out.println();
                }
            } catch (IOException exception) {
                throw new UncheckedIOException("Не удалось прочитать содержимое файла", exception);
            }
        }
    }

    private void printArchiveDetails(ArchiveDto archive) {
        System.out.println("archiveName: " + archive.getArchiveName());
        System.out.println("createdAt: " + archive.getCreatedAt());
        System.out.println("files: " + archive.getFileNames());
    }

    private Map<String, InputStream> openFiles(String[] filePaths) {
        Map<String, InputStream> files = new LinkedHashMap<>();

        for (String filePathValue : filePaths) {
            Path filePath = Path.of(filePathValue);
            try {
                files.put(filePath.getFileName().toString(), Files.newInputStream(filePath));
            } catch (IOException exception) {
                closeFiles(files);
                throw new UncheckedIOException("Не удалось открыть файл %s".formatted(filePath), exception);
            }
        }

        return files;
    }

    private void closeFiles(Map<String, InputStream> files) {
        for (InputStream inputStream : files.values()) {
            try {
                inputStream.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void requireLength(String[] parts, int expected, String message) {
        if (parts.length < expected) {
            throw new IllegalArgumentException(message);
        }
    }

    private boolean isExit(String line) {
        return "exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line);
    }

    private void printWelcome() {
        System.out.println("Консольное хранилище архивов запущено.");
        printHelp();
    }

    private void printHelp() {
        System.out.println("Команды:");
        System.out.println("help");
        System.out.println("archives");
        System.out.println("archive get <archiveName>");
        System.out.println("archive create <archiveName> [filePath...]");
        System.out.println("archive rename <archiveName> <newArchiveName>");
        System.out.println("archive delete <archiveName>");
        System.out.println("file get <archiveName> <fileName>");
        System.out.println("file get-files <archiveName>");
        System.out.println("file add <archiveName> <filePath>");
        System.out.println("file add-many <archiveName> <filePath...>");
        System.out.println("file remove <archiveName> <fileName>");
        System.out.println("exit | quit");
    }
}
