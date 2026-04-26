package ru.vsu.file.component.exception.handler;

public interface ExceptionHandler<T> {
    T handle(Exception exception);
}
