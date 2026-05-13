package ru.vsu.file.console;

import ru.vsu.file.control.console.ConsoleArchiveController;
import ru.vsu.file.control.console.Response;
import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
                    System.out.println("Ð—Ð°Ð²ÐµÑ€ÑˆÐµÐ½Ð¸Ðµ Ñ€Ð°Ð±Ð¾Ñ‚Ñ‹.");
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
                default -> System.out.println("ÐÐµÐ¸Ð·Ð²ÐµÑÑ‚Ð½Ð°Ñ ÐºÐ¾Ð¼Ð°Ð½Ð´Ð°. Ð’Ð²ÐµÐ´Ð¸Ñ‚Ðµ help.");
            }
        } catch (IllegalArgumentException | UncheckedIOException exception) {
            System.out.println("ÐžÑˆÐ¸Ð±ÐºÐ°: " + exception.getMessage());
        }
    }

    private void executeArchiveCommand(String[] parts) {
        requireLength(parts, 2, "ÐÐµÐ´Ð¾ÑÑ‚Ð°Ñ‚Ð¾Ñ‡Ð½Ð¾ Ð°Ñ€Ð³ÑƒÐ¼ÐµÐ½Ñ‚Ð¾Ð² Ð´Ð»Ñ archive");

        switch (parts[1]) {
            case "get" -> {
                requireLength(parts, 3, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: archive get <archiveName>");
                printArchive(controller.getArchive(parts[2]));
            }
            case "create" -> {
                requireLength(parts, 3, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: archive create <archiveName> [filePath...]");
                List<FileDto> files = openFiles(Arrays.copyOfRange(parts, 3, parts.length));
                try {
                    printArchive(controller.createArchive(parts[2], files));
                } finally {
                    closeFiles(files);
                }
            }
            case "rename" -> {
                requireLength(parts, 4, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: archive rename <archiveName> <newArchiveName>");
                printArchive(controller.updateArchive(parts[2], parts[3]));
            }
            case "delete" -> {
                requireLength(parts, 3, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: archive delete <archiveName>");
                printArchive(controller.removeArchive(parts[2]));
            }
            default -> System.out.println("ÐÐµÐ¸Ð·Ð²ÐµÑÑ‚Ð½Ð°Ñ Ð¿Ð¾Ð´ÐºÐ¾Ð¼Ð°Ð½Ð´Ð° archive. Ð’Ð²ÐµÐ´Ð¸Ñ‚Ðµ help.");
        }
    }

    private void executeFileCommand(String[] parts) {
        requireLength(parts, 2, "ÐÐµÐ´Ð¾ÑÑ‚Ð°Ñ‚Ð¾Ñ‡Ð½Ð¾ Ð°Ñ€Ð³ÑƒÐ¼ÐµÐ½Ñ‚Ð¾Ð² Ð´Ð»Ñ file");

        switch (parts[1]) {
            case "get" -> {
                requireLength(parts, 4, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: file get <archiveName> <fileName>");
                printFile(controller.getFile(parts[2], parts[3]));
            }
            case "get-files" -> {
                requireLength(parts, 3, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: file get-files <archiveName>");
                printFiles(controller.getFiles(parts[2]));
            }
            case "add" -> {
                requireLength(parts, 4, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: file add <archiveName> <filePath>");
                Path filePath = Path.of(parts[3]);
                try (InputStream inputStream = Files.newInputStream(filePath)) {
                    printArchive(controller.addFile(parts[2], new FileDto(filePath.getFileName().toString(), inputStream)));
                } catch (IOException exception) {
                    throw new UncheckedIOException("ÐÐµ ÑƒÐ´Ð°Ð»Ð¾ÑÑŒ Ð¾Ñ‚ÐºÑ€Ñ‹Ñ‚ÑŒ Ñ„Ð°Ð¹Ð» %s".formatted(filePath), exception);
                }
            }
            case "add-many" -> {
                requireLength(parts, 4, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: file add-many <archiveName> <filePath...>");
                List<FileDto> files = openFiles(Arrays.copyOfRange(parts, 3, parts.length));
                try {
                    printArchive(controller.addFiles(parts[2], files));
                } finally {
                    closeFiles(files);
                }
            }
            case "remove" -> {
                requireLength(parts, 4, "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸Ðµ: file remove <archiveName> <fileName>");
                printArchive(controller.removeFile(parts[2], parts[3]));
            }
            default -> System.out.println("ÐÐµÐ¸Ð·Ð²ÐµÑÑ‚Ð½Ð°Ñ Ð¿Ð¾Ð´ÐºÐ¾Ð¼Ð°Ð½Ð´Ð° file. Ð’Ð²ÐµÐ´Ð¸Ñ‚Ðµ help.");
        }
    }

    private void printArchives(Response<List<ArchiveDto>> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        List<ArchiveDto> archives = response.body();

        if (archives.isEmpty()) {
            System.out.println("ÐÑ€Ñ…Ð¸Ð²Ñ‹ Ð¾Ñ‚ÑÑƒÑ‚ÑÑ‚Ð²ÑƒÑŽÑ‚.");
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

    private void printFile(Response<FileDto> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        try (InputStream inputStream = response.body().inputStream()) {
            String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            System.out.println(content);
        } catch (IOException exception) {
            throw new UncheckedIOException("ÐÐµ ÑƒÐ´Ð°Ð»Ð¾ÑÑŒ Ð¿Ñ€Ð¾Ñ‡Ð¸Ñ‚Ð°Ñ‚ÑŒ ÑÐ¾Ð´ÐµÑ€Ð¶Ð¸Ð¼Ð¾Ðµ Ñ„Ð°Ð¹Ð»Ð°", exception);
        }
    }

    private void printFiles(Response<List<FileDto>> response) {
        if (response.error() != null) {
            System.out.println(response.error());
            return;
        }

        List<FileDto> files = response.body();

        for (int index = 0; index < files.size(); index++) {
            try (InputStream inputStream = files.get(index).inputStream()) {
                String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                System.out.println(content);
                if (index < files.size() - 1) {
                    System.out.println();
                }
            } catch (IOException exception) {
                throw new UncheckedIOException("ÐÐµ ÑƒÐ´Ð°Ð»Ð¾ÑÑŒ Ð¿Ñ€Ð¾Ñ‡Ð¸Ñ‚Ð°Ñ‚ÑŒ ÑÐ¾Ð´ÐµÑ€Ð¶Ð¸Ð¼Ð¾Ðµ Ñ„Ð°Ð¹Ð»Ð°", exception);
            }
        }
    }

    private void printArchiveDetails(ArchiveDto archive) {
        System.out.println("archiveName: " + archive.getArchiveName());
        System.out.println("createdAt: " + archive.getCreatedAt());
        System.out.println("files: " + archive.getFileNames());
    }

    private List<FileDto> openFiles(String[] filePaths) {
        List<FileDto> files = new ArrayList<>();

        for (String filePathValue : filePaths) {
            Path filePath = Path.of(filePathValue);
            try {
                files.add(new FileDto(filePath.getFileName().toString(), Files.newInputStream(filePath)));
            } catch (IOException exception) {
                closeFiles(files);
                throw new UncheckedIOException("ÐÐµ ÑƒÐ´Ð°Ð»Ð¾ÑÑŒ Ð¾Ñ‚ÐºÑ€Ñ‹Ñ‚ÑŒ Ñ„Ð°Ð¹Ð» %s".formatted(filePath), exception);
            }
        }

        return files;
    }

    private void closeFiles(List<FileDto> files) {
        for (FileDto file : files) {
            try {
                file.inputStream().close();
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
        System.out.println("ÐšÐ¾Ð½ÑÐ¾Ð»ÑŒÐ½Ð¾Ðµ Ñ…Ñ€Ð°Ð½Ð¸Ð»Ð¸Ñ‰Ðµ Ð°Ñ€Ñ…Ð¸Ð²Ð¾Ð² Ð·Ð°Ð¿ÑƒÑ‰ÐµÐ½Ð¾.");
        printHelp();
    }

    private void printHelp() {
        System.out.println("ÐšÐ¾Ð¼Ð°Ð½Ð´Ñ‹:");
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
