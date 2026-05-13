package ru.vsu.file.console.command;

import ru.vsu.file.controller.console.ConsoleArchiveController;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.util.ConsoleCommandSupport;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class FileCommand implements Command {
    private final ConsoleArchiveController controller;

    public FileCommand(ConsoleArchiveController controller) {
        this.controller = controller;
    }

    @Override
    public String getName() {
        return "file";
    }

    @Override
    public void execute(String[] args) {
        ConsoleCommandSupport.executeSafely(() -> {
            ConsoleCommandSupport.requireLength(args, 1, "Недостаточно аргументов для file");

            switch (args[0]) {
                case "get" -> get(args);
                case "get-files" -> getFiles(args);
                case "add" -> add(args);
                case "add-many" -> addMany(args);
                case "remove" -> remove(args);
                case null, default -> System.out.println("Неизвестная подкоманда file. Введите help.");
            }
        });
    }

    private void get(String[] args) {
        ConsoleCommandSupport.requireLength(args, 3, "Использование: file get <archiveName> <fileName>");
        ConsoleCommandSupport.printFile(controller.getFile(args[1], args[2]));
    }

    private void getFiles(String[] args) {
        ConsoleCommandSupport.requireLength(args, 2, "Использование: file get-files <archiveName>");
        ConsoleCommandSupport.printFiles(controller.getFiles(args[1]));
    }

    private void add(String[] args) {
        ConsoleCommandSupport.requireLength(args, 3, "Использование: file add <archiveName> <filePath>");
        Path filePath = Path.of(args[2]);
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            FileDto file = new FileDto(filePath.getFileName().toString(), inputStream);
            ConsoleCommandSupport.printArchive(controller.addFile(args[1], file));
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось открыть файл %s".formatted(filePath), exception);
        }
    }

    private void addMany(String[] args) {
        ConsoleCommandSupport.requireLength(args, 3, "Использование: file add-many <archiveName> <filePath...>");
        List<FileDto> files = ConsoleCommandSupport.openFiles(Arrays.copyOfRange(args, 2, args.length));
        try {
            ConsoleCommandSupport.printArchive(controller.addFiles(args[1], files));
        } finally {
            ConsoleCommandSupport.closeFiles(files);
        }
    }

    private void remove(String[] args) {
        ConsoleCommandSupport.requireLength(args, 3, "Использование: file remove <archiveName> <fileName>");
        ConsoleCommandSupport.printArchive(controller.removeFile(args[1], args[2]));
    }
}
