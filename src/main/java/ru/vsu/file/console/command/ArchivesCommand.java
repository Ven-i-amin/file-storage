package ru.vsu.file.console.command;

import ru.vsu.file.controller.console.ConsoleArchiveController;
import ru.vsu.file.util.ConsoleCommandSupport;

public class ArchivesCommand implements Command {
    private final ConsoleArchiveController controller;

    public ArchivesCommand(ConsoleArchiveController controller) {
        this.controller = controller;
    }

    @Override
    public String getName() {
        return "archives";
    }

    @Override
    public void execute(String[] args) {
        ConsoleCommandSupport.executeSafely(() ->
                ConsoleCommandSupport.printArchives(controller.getAllArchives())
        );
    }
}
