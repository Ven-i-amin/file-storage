package ru.vsu.file.component.exception.handler;

import ru.vsu.file.component.exception.*;

public class ConsoleExceptionHandler implements ExceptionHandler<String> {
    public String handle(Exception exception) {
        if (isExecutionException(exception)) {
            return "Ошибка выполнения: " + exception.getMessage();
        }

        if (isExpectedException(exception)) {
            return "Ошибка: " + exception.getMessage();
        }

        return "Непредвиденная ошибка: " + exception.getMessage();
    }
}
