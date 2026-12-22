package repository;

import model.SubmittedDocument;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public final class ApplicationDocumentStorage {
    private static final String UPLOAD_DIRECTORY = "APP_UPLOAD_DIR";

    private ApplicationDocumentStorage() {
    }

    public static SubmittedDocument store(File source, String registrationNumber) {
        if (source == null || !source.isFile()) {
            throw new IllegalArgumentException("Select an existing document.");
        }

        Path root = uploadRoot();
        Path studentDirectory = root.resolve(safeSegment(registrationNumber)).normalize();
        if (!studentDirectory.startsWith(root)) {
            throw new IllegalArgumentException("Invalid registration number for document storage.");
        }

        String originalName = source.getName();
        String storedName = UUID.randomUUID() + "-" + safeSegment(originalName);
        Path destination = studentDirectory.resolve(storedName).normalize();
        try {
            Files.createDirectories(studentDirectory);
            Files.copy(source.toPath(), destination, StandardCopyOption.COPY_ATTRIBUTES);
            return new SubmittedDocument(originalName, destination.toString());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not store " + originalName + ".", exception);
        }
    }

    public static void open(SubmittedDocument document) throws IOException {
        if (document == null || document.storedPath.isEmpty()) {
            throw new IOException("This attachment has no stored file.");
        }
        Path file = Paths.get(document.storedPath).toAbsolutePath().normalize();
        if (!Files.isRegularFile(file)) {
            throw new IOException("The stored attachment could not be found.");
        }
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            throw new IOException("Opening files is not supported on this computer.");
        }
        Desktop.getDesktop().open(file.toFile());
    }

    public static void deleteQuietly(SubmittedDocument document) {
        if (document == null || document.storedPath.isEmpty()) return;
        try {
            Path root = uploadRoot();
            Path file = Paths.get(document.storedPath).toAbsolutePath().normalize();
            if (file.startsWith(root)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ignored) {
            // Best-effort cleanup for removed draft attachments.
        }
    }

    private static Path uploadRoot() {
        String configuredDirectory = System.getProperty(UPLOAD_DIRECTORY);
        if (configuredDirectory == null || configuredDirectory.trim().isEmpty()) {
            configuredDirectory = System.getenv(UPLOAD_DIRECTORY);
        }
        Path directory = configuredDirectory == null || configuredDirectory.trim().isEmpty()
                ? Paths.get("uploads", "application-documents")
                : Paths.get(configuredDirectory);
        return directory.toAbsolutePath().normalize();
    }

    private static String safeSegment(String value) {
        if (value == null || value.trim().isEmpty()) return "unknown";
        return value.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}