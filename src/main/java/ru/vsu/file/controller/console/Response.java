package ru.vsu.file.controller.console;

public record Response<T>(
        T body,
        String error
) {
}
