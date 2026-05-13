package ru.vsu.file.component.exception.handler;

import ru.vsu.file.component.exception.ExpectedException;
import ru.vsu.file.component.exception.ExecutionException;

public interface ExceptionHandler<T> {
    T handle(Exception exception);

    default boolean isExecutionException(Exception exception) {
        return exception instanceof ExecutionException;
    }

    default boolean isExpectedException(Exception exception) {
        return exception instanceof ExpectedException;
    }
}
