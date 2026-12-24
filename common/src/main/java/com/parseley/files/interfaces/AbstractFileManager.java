package com.parseley.files.interfaces;

import com.parseley.files.types.JsonCustomFile;
import org.spongepowered.configurate.BasicConfigurationNode;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public abstract class AbstractFileManager<F> {

    protected final Path path;

    public AbstractFileManager(final Path path) {
        this.path = path;
    }

    public abstract Optional<BasicConfigurationNode> getConfig(final Path path);

    public abstract Optional<JsonCustomFile> getCustomFile(final Path path);

    public abstract F addPath(final Path path);

    public abstract F init();

    public F extractFile(final String input, final Predicate<? super JarEntry> predicate) {
        final Path output = this.path.resolve(input);

        if (Files.exists(output)) {
            return (F) this;
        }

        createDirectoryIfNeeded(output.getParent());

        try (final JarFile jarFile = new JarFile(Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI()).toFile())) {
            getEntry(jarFile, predicate).ifPresentOrElse(entry -> {
                if (Files.exists(output)) {
                    return;
                }

                try (final InputStream stream = jarFile.getInputStream(entry)) {
                    Files.copy(stream, output);
                } catch (final IOException exception) {
                    throw new RuntimeException("Failed to copy %s to %s".formatted(input, output), exception);
                }
            }, () -> {
                throw new RuntimeException("Failed to find %s in the jar!".formatted(input));
            });
        } catch (final IOException | URISyntaxException exception) {
            exception.printStackTrace();
        }

        return (F) this;
    }

    public Optional<JarEntry> getEntry(final JarFile jarFile, final Predicate<? super JarEntry> predicate) {
        JarEntry target = null;

        for (final JarEntry entry : Collections.list(jarFile.entries())) {
            final String entryName = entry.getName();

            if (entryName.endsWith(".class") || entryName.startsWith("META-INF") || entryName.equalsIgnoreCase("velocity-plugin.json")) continue;
            if (!predicate.test(entry)) continue;

            target = entry;

            break;
        }

        return Optional.ofNullable(target);
    }

    public void createDirectoryIfNeeded(Path path) {
        try {
            if (!Files.exists(path)) {
                Files.createDirectory(path);
            }
        } catch (final Exception exception) {
            exception.printStackTrace();
        }
    }

    public void createFileIfNeeded(Path path) {
        try {
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
        } catch (final Exception exception) {
            exception.printStackTrace();
        }
    }

    public boolean isEmpty(final Path path) {
        try {
            return Files.size(path) == 0;
        } catch (final IOException exception) {
            return true;
        }
    }
}