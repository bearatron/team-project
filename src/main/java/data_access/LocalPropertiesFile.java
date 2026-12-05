package data_access;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Reads and atomically replaces a small local properties store. */
final class LocalPropertiesFile {
    private final Path path;

    LocalPropertiesFile(Path path) {
        this.path = path;
    }

    Properties read() {
        final Properties properties = new Properties();
        if (!Files.exists(path)) {
            return properties;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            properties.load(reader);
            return properties;
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read " + path, exception);
        }
    }

    void write(Properties properties) {
        final Path absolutePath = path.toAbsolutePath();
        final Path parent = absolutePath.getParent();
        String prefix = absolutePath.getFileName().toString();
        while (prefix.length() < 3) {
            prefix += "_";
        }

        try {
            Files.createDirectories(parent);
            final Path temporaryFile = Files.createTempFile(parent, prefix, ".tmp");
            try {
                try (Writer writer = Files.newBufferedWriter(temporaryFile)) {
                    properties.store(writer, "Food Truck Finder local data");
                }
                moveIntoPlace(temporaryFile, absolutePath);
            } finally {
                Files.deleteIfExists(temporaryFile);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not save " + path, exception);
        }
    }

    private static void moveIntoPlace(Path source, Path destination) throws IOException {
        try {
            Files.move(source, destination, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
