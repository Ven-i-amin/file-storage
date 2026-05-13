package ru.vsu.file.console.command;

import ru.vsu.file.controller.console.ConsoleArchiveController;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.util.ConsoleCommandSupport;

import java.util.Arrays;
import java.util.List;

public class ArchiveCommand implements Command {
    private final ConsoleArchiveController controller;

    public ArchiveCommand(ConsoleArchiveController controller) {
        this.controller = controller;
    }

    @Override
    public String getName() {
        return "archive";
    }

    @Override
    public void execute(String[] args) {
        ConsoleCommandSupport.executeSafely(() -> {
            ConsoleCommandSupport.requireLength(args, 1, "Недостаточно аргументов для archive");

            if ("get".equals(args[0])) {
                get(args);
            } else if ("create".equals(args[0])) {
                create(args);
            } else if ("rename".equals(args[0])) {
                rename(args);
            } else if ("delete".equals(args[0])) {
                delete(args);
            } else {
                System.out.println("Неизвестная подкоманда archive. Введите help.");
            }
        });
    }

    private void get(String[] args) {
        ConsoleCommandSupport.requireLength(args, 2, "Использование: archive get <archiveName>");
        ConsoleCommandSupport.printArchive(controller.getArchive(args[1]));
    }

    private void create(String[] args) {
        ConsoleCommandSupport.requireLength(args, 2, "Использование: archive create <archiveName> [filePath...]");
        List<FileDto> files = ConsoleCommandSupport.openFiles(Arrays.copyOfRange(args, 2, args.length));
        try {
            ConsoleCommandSupport.printArchive(controller.createArchive(args[1], files));
        } finally {
            ConsoleCommandSupport.closeFiles(files);
        }
    }

    private void rename(String[] args) {
        ConsoleCommandSupport.requireLength(args, 3, "Использование: archive rename <archiveName> <newArchiveName>");
        ConsoleCommandSupport.printArchive(controller.updateArchive(args[1], args[2]));
    }

    private void delete(String[] args) {
        ConsoleCommandSupport.requireLength(args, 2, "Использование: archive delete <archiveName>");
        ConsoleCommandSupport.printArchive(controller.removeArchive(args[1]));
    }
}
