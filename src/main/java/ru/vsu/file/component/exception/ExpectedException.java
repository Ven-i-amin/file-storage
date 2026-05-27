package ru.vsu.file.component.exception;

public class ExpectedException extends RuntimeException {
    public ExpectedException(String message) {
        super(message);
    }

    public ExpectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
