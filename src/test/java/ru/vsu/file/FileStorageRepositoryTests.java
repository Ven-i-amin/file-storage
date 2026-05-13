package ru.vsu.file;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.vsu.file.model.dto.FileDto;
import ru.vsu.file.repository.FileStorageRepository;
import ru.vsu.file.repository.FileStorageRepositoryImpl;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class FileStorageRepositoryTests {

	@TempDir
	Path tempDir;

	FileStorageRepository archiveRepository;

	@BeforeEach
	void createRepository() {
		archiveRepository = new FileStorageRepositoryImpl(tempDir.toString());
	}

	@Test
	@DisplayName("create archive in local storage")
	void createArchiveTest() {
		archiveRepository.saveArchive("archive");

		boolean actualArchive = Files.exists(tempDir.resolve("archive"));

		assertThat(actualArchive).isTrue();
	}

	@Test
	@DisplayName("save file to archive in local storage")
	void saveFileTest() throws IOException {
		Files.createDirectory(tempDir.resolve("archive"));

		archiveRepository.saveFile(
				"archive",
				new FileDto(
						"file.txt",
						new ByteArrayInputStream(
								"Hello world".getBytes(StandardCharsets.UTF_8)
						)
				)
		);

		InputStream actualFile = Files.newInputStream(
				tempDir
				.resolve("archive")
				.resolve("file.txt")
		);

		InputStream expectedFile = new ByteArrayInputStream(
				"Hello world".getBytes(StandardCharsets.UTF_8)
		);

		assertThat(actualFile.readAllBytes()).isEqualTo(expectedFile.readAllBytes());
	}

	@Test
	@DisplayName("update archive in local storage")
	void updateArchive() throws IOException {
		Files.createDirectory(tempDir.resolve("archive"));

		archiveRepository.updateArchive("archive", "new-name");

		boolean actualArchive = Files.exists(tempDir.resolve("new-name"));

		assertThat(actualArchive).isTrue();
	}

	@Test
	@DisplayName("remove archive from local storage")
	void removeArchiveTest() throws IOException {
		Files.createDirectory(tempDir.resolve("archive"));

		archiveRepository.removeArchive("archive");

		boolean actualArchive = Files.exists(tempDir.resolve("archive"));

		assertThat(actualArchive).isFalse();
	}
}
