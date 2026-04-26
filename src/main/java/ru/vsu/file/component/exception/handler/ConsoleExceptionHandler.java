package ru.vsu.file.component.exception.handler;

import ru.vsu.file.component.exception.*;

public class ConsoleExceptionHandler implements ExceptionHandler<String> {
    public String handle(Exception exception) {
        if (exception instanceof InternalServerException) {
            return "Ошибка выполнения: " + exception.getMessage();
        }

        if (exception instanceof ArchiveNotFoundException
                || exception instanceof ArchiveAlreadyExistsException
                || exception instanceof FileNotFoundException
                || exception instanceof FileAlreadyExistsException
                || exception instanceof IllegalArgumentException) {
            return "Ошибка: " + exception.getMessage();
        }

        return "Непредвиденная ошибка: " + exception.getMessage();
    }
}
