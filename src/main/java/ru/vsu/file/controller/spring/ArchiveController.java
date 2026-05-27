package ru.vsu.file.controller.spring;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.vsu.file.component.exception.ExpectedException;
import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.model.request.ArchiveCreateRequest;
import ru.vsu.file.service.ArchiveStorageService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/archives")
public class ArchiveController {

    private final ArchiveStorageService archiveService;

    public ArchiveController(ArchiveStorageService archiveService) {
        this.archiveService = archiveService;
    }

    @GetMapping
    public ResponseEntity<List<ArchiveDto>> getAllArchives() {
        return ResponseEntity.ok(archiveService.getAllArchives());
    }

    @GetMapping("/{archiveName}")
    public ResponseEntity<ArchiveDto> getArchive(@PathVariable String archiveName) {
        return ResponseEntity.ok(archiveService.getArchive(archiveName));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArchiveDto> createArchive(
            @RequestParam String archiveName,
            @RequestParam List<MultipartFile> files
    ) throws IOException {
        List<FileDto> fileDtos = toFileDtos(files);
        ArchiveDto created = archiveService.createArchive(new ArchiveCreateRequest(archiveName, fileDtos));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{archiveName}")
    public ResponseEntity<ArchiveDto> updateArchive(
            @PathVariable String archiveName,
            @RequestParam String newArchiveName
    ) {
        return ResponseEntity.ok(archiveService.updateArchive(archiveName, newArchiveName));
    }

    @DeleteMapping("/{archiveName}")
    public ResponseEntity<ArchiveDto> removeArchive(@PathVariable String archiveName) {
        return ResponseEntity.ok(archiveService.removeArchive(archiveName));
    }

    @GetMapping("/{archiveName}/files")
    public ResponseEntity<List<String>> getFiles(@PathVariable String archiveName) {
        List<String> fileNames = archiveService.getFiles(archiveName).stream()
                .map(FileDto::fileName)
                .toList();
        return ResponseEntity.ok(fileNames);
    }

    @GetMapping("/{archiveName}/files/{fileName}")
    public ResponseEntity<InputStreamResource> getFile(
            @PathVariable String archiveName,
            @PathVariable String fileName
    ) {
        FileDto file = archiveService.getFile(archiveName, fileName);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(file.inputStream()));
    }

    @PostMapping(value = "/{archiveName}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArchiveDto> addFiles(
            @PathVariable String archiveName,
            @RequestParam List<MultipartFile> files
    ) throws IOException {
        return ResponseEntity.ok(archiveService.addFiles(archiveName, toFileDtos(files)));
    }

    @PostMapping(value = "/{archiveName}/files/{fileName}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArchiveDto> addFile(
            @PathVariable String archiveName,
            @PathVariable String fileName,
            @RequestParam MultipartFile file
    ) throws IOException {
        FileDto fileDto = new FileDto(fileName, file.getInputStream());
        return ResponseEntity.ok(archiveService.addFile(archiveName, fileDto));
    }

    @DeleteMapping("/{archiveName}/files/{fileName}")
    public ResponseEntity<ArchiveDto> removeFile(
            @PathVariable String archiveName,
            @PathVariable String fileName
    ) {
        return ResponseEntity.ok(archiveService.removeFile(archiveName, fileName));
    }

    @ExceptionHandler(ExpectedException.class)
    public ResponseEntity<String> handleExpectedException(ExpectedException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
    }

    private List<FileDto> toFileDtos(List<MultipartFile> files) throws IOException {
        List<FileDto> result = new java.util.ArrayList<>();
        for (MultipartFile file : files) {
            result.add(new FileDto(file.getOriginalFilename(), file.getInputStream()));
        }
        return result;
    }
}