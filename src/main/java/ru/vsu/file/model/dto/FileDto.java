package ru.vsu.file.model.dto;

import java.io.InputStream;

public record FileDto(
        String fileName,
        InputStream inputStream
) {
}
