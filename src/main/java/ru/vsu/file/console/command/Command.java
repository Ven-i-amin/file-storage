package ru.vsu.file.console.command;

public interface Command {
    String getName();

    void execute(String[] args);
}
