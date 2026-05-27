package ru.vsu.file.repository;

import ru.vsu.file.component.ArchiveMapper;
import ru.vsu.file.component.exception.ArchiveAlreadyExistsException;
import ru.vsu.file.component.exception.ArchiveNotFoundException;
import ru.vsu.file.component.exception.InternalServerException;
import ru.vsu.file.model.entity.Archive;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ArchiveRepositoryPostgresql implements ArchiveRepository {
    public static final String NOT_UNIQUE_EXCEPTION_CODE = "23505";
    private final Connection connection;

    public ArchiveRepositoryPostgresql(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Optional<Archive> findById(Long archiveId) {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT id, archive_name, file_names, created_at
                FROM archives
                WHERE id = ?
                """)) {
            statement.setLong(1, archiveId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return Optional.ofNullable(ArchiveMapper.toEntity(result));
            } else {
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public Optional<Archive> findByName(String archiveName) {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT id, archive_name, file_names, created_at
                FROM archives
                WHERE archive_name = ?
                """)) {
            statement.setString(1, archiveName);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return Optional.ofNullable(ArchiveMapper.toEntity(result));
            } else {
                throw new ArchiveNotFoundException(archiveName);
            }
        } catch (SQLException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public List<Archive> findAll() {
        List<Archive> archives = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT id, archive_name, file_names, created_at
                FROM archives
                """)) {
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                archives.add(ArchiveMapper.toEntity(result));
            }

            return archives;
        } catch (SQLException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public Archive save(Archive archive) {
        if (archive.getId() == null) {
            return create(archive);
        }

        return update(archive);
    }

    private Archive create(Archive archive) {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO archives (archive_name, file_names)
                VALUES (?, ?)
                RETURNING id, archive_name, file_names, created_at
                """)) {
            Array filesNamesSql = connection.createArrayOf(
                    "text",
                    archive.getFileNames().toArray(String[]::new)
            );

            statement.setString(1, archive.getArchiveName());
            statement.setArray(2, filesNamesSql);

            ResultSet result = statement.executeQuery();

            result.next();

            return ArchiveMapper.toEntity(result);
        } catch (SQLException e) {
            if (NOT_UNIQUE_EXCEPTION_CODE.equals(e.getSQLState())) {
                throw new ArchiveAlreadyExistsException(archive.getArchiveName());
            }

            throw new InternalServerException(e.getMessage(), e);
        }
    }

    private Archive update(Archive archive) {
        try (PreparedStatement statement = connection.prepareStatement("""
                UPDATE archives
                SET archive_name = ?, file_names = ?
                WHERE id = ?
                RETURNING id, archive_name, file_names, created_at
                """)) {
            Array filesNamesSql = connection.createArrayOf(
                    "text",
                    archive.getFileNames().toArray(String[]::new)
            );

            statement.setString(1, archive.getArchiveName());
            statement.setArray(2, filesNamesSql);
            statement.setLong(3, archive.getId());

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return ArchiveMapper.toEntity(result);
            }

            throw new ArchiveNotFoundException(archive.getArchiveName());
        } catch (SQLException e) {
            if (NOT_UNIQUE_EXCEPTION_CODE.equals(e.getSQLState())) {
                throw new ArchiveAlreadyExistsException(archive.getArchiveName());
            }

            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public Archive delete(String archiveName) {
        try (PreparedStatement statement = connection.prepareStatement("""
                DELETE FROM archives
                WHERE archive_name = ?
                RETURNING id, archive_name, file_names, created_at
                """)) {
            statement.setString(1, archiveName);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return ArchiveMapper.toEntity(result);
            } else {
                throw new ArchiveNotFoundException(archiveName);
            }
        } catch (SQLException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public Archive addFile(String archiveName, String fileName) {
        try (PreparedStatement statement = connection.prepareStatement("""
                UPDATE archives
                SET file_names = array_append(file_names, ?)
                WHERE archive_name = ?
                RETURNING id, archive_name, file_names, created_at
                """)) {
            statement.setString(1, fileName);
            statement.setString(2, archiveName);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return ArchiveMapper.toEntity(result);
            } else {
                throw new ArchiveNotFoundException(archiveName);
            }
        } catch (SQLException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public Archive addFiles(String archiveName, List<String> fileNames) {
        try (PreparedStatement statement = connection.prepareStatement("""
                UPDATE archives
                SET file_names = file_names || ?
                WHERE archive_name = ?
                RETURNING id, archive_name, file_names, created_at
                """)) {
            Array fileNamesSql = connection.createArrayOf(
                    "text",
                    fileNames.toArray(String[]::new)
            );

            statement.setArray(1, fileNamesSql);
            statement.setString(2, archiveName);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return ArchiveMapper.toEntity(result);
            } else {
                throw new ArchiveNotFoundException(archiveName);
            }
        } catch (SQLException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public Archive removeFile(String archiveName, String fileName) {
        try (PreparedStatement statement = connection.prepareStatement("""
                UPDATE archives
                SET file_names = array_remove(file_names, ?)
                WHERE archive_name = ?
                RETURNING id, archive_name, file_names, created_at
                """)) {
            statement.setString(1, fileName);
            statement.setString(2, archiveName);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return ArchiveMapper.toEntity(result);
            } else {
                throw new ArchiveNotFoundException(archiveName);
            }
        } catch (SQLException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }

    @Override
    public boolean existByName(String archiveName) {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT 1
                FROM archives
                WHERE archive_name = ?
                """)) {
            statement.setString(1, archiveName);

            ResultSet result = statement.executeQuery();

            return result.next();
        } catch (SQLException e) {
            throw new InternalServerException(e.getMessage(), e);
        }
    }
}
