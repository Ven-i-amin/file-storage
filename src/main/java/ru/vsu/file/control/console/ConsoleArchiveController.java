package ru.vsu.file.control.console;

import ru.vsu.file.component.exception.handler.ConsoleExceptionHandler;
import ru.vsu.file.component.exception.handler.ExceptionHandler;
import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.request.ArchiveCreateRequest;
import ru.vsu.file.service.ArchiveStorageService;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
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

    public Response<ArchiveDto> createArchive(String archiveName, Map<String, InputStream> files) {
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

    public Response<InputStream> getFile(String archiveName, String fileName) {
        return handle(() -> archiveService.getFile(archiveName, fileName));
    }

    public Response<List<InputStream>> getFiles(String archiveName) {
        return handle(() -> archiveService.getFiles(archiveName));
    }

    public Response<ArchiveDto> addFile(String archiveName, String fileName, InputStream file) {
        return handle(() -> archiveService.addFile(archiveName, fileName, file));
    }

    public Response<ArchiveDto> addFiles(String archiveName, Map<String, InputStream> files) {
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
