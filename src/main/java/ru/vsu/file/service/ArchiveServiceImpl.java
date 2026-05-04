package ru.vsu.file.service;

import ru.vsu.file.component.ArchiveMapper;
import ru.vsu.file.component.exception.ArchiveNotFoundException;
import ru.vsu.file.model.dto.ArchiveDto;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.model.entity.Archive;
import ru.vsu.file.model.request.ArchiveCreateRequest;
import ru.vsu.file.repository.ArchiveRepository;

import java.util.List;

public class ArchiveServiceImpl implements ArchiveService {
    private final ArchiveRepository archiveRepository;

    public ArchiveServiceImpl(
            ArchiveRepository archiveRepository
    ) {
        this.archiveRepository = archiveRepository;
    }

    @Override
    public ArchiveDto getArchive(String archiveName) {
        Archive archive = archiveRepository.findByName(archiveName).orElseThrow(
                () -> new ArchiveNotFoundException(archiveName)
        );

        return ArchiveMapper.toDto(archive);
    }

    @Override
    public List<ArchiveDto> getAllArchives() {
        return archiveRepository.findAll()
                .stream()
                .map(ArchiveMapper::toDto)
                .toList();
    }

    @Override
    public ArchiveDto addFile(String archiveName, FileDto file) {
        Archive archive = archiveRepository.addFile(archiveName, file.fileName());

        return ArchiveMapper.toDto(archive);
    }

    @Override
    public ArchiveDto addFiles(String archiveName, List<FileDto> files) {
        Archive archive = archiveRepository.addFiles(
                archiveName,
                files.stream()
                        .map(FileDto::fileName)
                        .toList()
        );

        return ArchiveMapper.toDto(archive);
    }

    @Override
    public ArchiveDto removeFile(String archiveName, String fileName) {
        Archive archive = archiveRepository.removeFile(archiveName, fileName);

        return ArchiveMapper.toDto(archive);
    }

    @Override
    public ArchiveDto createArchive(ArchiveCreateRequest archive) {
        Archive newArchive = ArchiveMapper.toEntity(archive);

        return ArchiveMapper.toDto(archiveRepository.save(newArchive));
    }

    @Override
    public ArchiveDto updateArchive(String archiveName, String newArchiveName) {
        Archive oldArchive = archiveRepository.findByName(archiveName).orElseThrow(
                () -> new ArchiveNotFoundException(archiveName)
        );

        oldArchive.setArchiveName(newArchiveName);

        return ArchiveMapper.toDto(archiveRepository.save(oldArchive));
    }

    @Override
    public ArchiveDto removeArchive(String archiveName) {
        return ArchiveMapper.toDto(archiveRepository.delete(archiveName));
    }
}
