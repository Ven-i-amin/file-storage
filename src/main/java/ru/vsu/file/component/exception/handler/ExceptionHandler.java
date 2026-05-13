package ru.vsu.file.component.exception.handler;

import ru.vsu.file.component.exception.ArchiveAlreadyExistsException;
import ru.vsu.file.component.exception.ArchiveNotFoundException;
import ru.vsu.file.component.exception.FileAlreadyExistsException;
import ru.vsu.file.component.exception.FileNotFoundException;
import ru.vsu.file.component.exception.InternalServerException;

public interface ExceptionHandler<T> {
    T handle(Exception exception);

    default boolean isExecutionException(Exception exception) {
        return exception instanceof InternalServerException;
    }

    default boolean isExpectedException(Exception exception) {
        return exception instanceof ArchiveNotFoundException
                || exception instanceof ArchiveAlreadyExistsException
                || exception instanceof FileNotFoundException
                || exception instanceof FileAlreadyExistsException
                || exception instanceof IllegalArgumentException;
    }
}
