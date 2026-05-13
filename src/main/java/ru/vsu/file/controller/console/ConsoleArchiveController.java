package ru.vsu.file.controller.console;

import ru.vsu.file.component.exception.handler.ConsoleExceptionHandler;
import ru.vsu.file.component.exception.handler.ExceptionHandler;
import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.model.request.ArchiveCreateRequest;
import ru.vsu.file.service.ArchiveStorageService;

import java.util.List;
import java.util.function.Supplier;

public class ConsoleArchiveController {
    private final ArchiveStorageService archiveService;
    private final ExceptionHandler<String> exceptionHandler;

    public ConsoleArchiveController(
            ArchiveStorageService archiveService,
            ConsoleExceptionHandler exceptionHandler
    ) {
        this.archiveService = archiveService;
        this.exceptionHandler = exceptionHandler;
    }

    public Response<ArchiveDto> getArchive(String archiveName) {
        return handle(() -> archiveService.getArchive(archiveName));
    }

    public Response<List<ArchiveDto>> getAllArchives() {
        return handle(archiveService::getAllArchives);
    }

    public Response<ArchiveDto> createArchive(String archiveName, List<FileDto> files) {
        return handle(() -> archiveService.createArchive(
                new ArchiveCreateRequest(
                        archiveName,
                        files
                )
        ));
    }

    public Response<ArchiveDto> updateArchive(String archiveName, String newArchiveName) {
        return handle(() -> archiveService.updateArchive(archiveName, newArchiveName));
    }

    public Response<ArchiveDto> removeArchive(String archiveName) {
        return handle(() -> archiveService.removeArchive(archiveName));
    }

    public Response<FileDto> getFile(String archiveName, String fileName) {
        return handle(() -> archiveService.getFile(archiveName, fileName));
    }

    public Response<List<FileDto>> getFiles(String archiveName) {
        return handle(() -> archiveService.getFiles(archiveName));
    }

    public Response<ArchiveDto> addFile(String archiveName, FileDto file) {
        return handle(() -> archiveService.addFile(archiveName, file));
    }

    public Response<ArchiveDto> addFiles(String archiveName, List<FileDto> files) {
        return handle(() -> archiveService.addFiles(archiveName, files));
    }

    public Response<ArchiveDto> removeFile(String archiveName, String fileName) {
        return handle(() -> archiveService.removeFile(archiveName, fileName));
    }

    private <T> Response<T> handle(Supplier<T> supplier) {
        try {
            return new Response<>(supplier.get(), null);
        } catch (Exception e) {
            return new Response<>(null, exceptionHandler.handle(e));
        }
    }
}
