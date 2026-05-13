package ru.vsu.file.component.exception;

public class InternalServerException extends ExecutionException {
    public InternalServerException(String message, Throwable cause) {
        super(message, cause);
    }
}
