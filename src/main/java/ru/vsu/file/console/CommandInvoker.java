package ru.vsu.file.console;

import ru.vsu.file.console.command.Command;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CommandInvoker {
    private final Map<String, Command> commands;

    public CommandInvoker(List<Command> commandList) {
        this.commands = commandList.stream().collect(Collectors.toMap(
                Command::getName,
                Function.identity()
        ));
    }

    public void invoke(String line) {
        String[] parts = line.split("\\s+");
        Command command = commands.get(parts[0]);
        if (command == null) {
            System.out.println("Неизвестная команда. Введите help.");
            return;
        }

        command.execute(Arrays.copyOfRange(parts, 1, parts.length));
    }
}
