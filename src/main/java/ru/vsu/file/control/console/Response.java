package ru.vsu.file.control.console;

public record Response<T>(
        T body,
        String error
) {
}
