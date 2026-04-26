package ru.vsu.file.control;

public record Response<T>(
        T body,
        String error
) {
}
