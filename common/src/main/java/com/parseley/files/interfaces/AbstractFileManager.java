package com.parseley.files.interfaces;

import com.parseley.files.types.JsonCustomFile;
import io.methvin.watcher.DirectoryChangeListener;
import org.spongepowered.configurate.BasicConfigurationNode;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

public abstract class AbstractFileManager<F> {

    protected final Path path;

    public AbstractFileManager(final Path path) {
        this.path = path;
    }

    public abstract Optional<BasicConfigurationNode> getConfig(final Path path);

    public abstract Optional<JsonCustomFile> getCustomFile(final Path path);

    public abstract F addPath(final Path path);

    public abstract F watchPath(final Path path, final String extension, final DirectoryChangeListener listener);

    public abstract boolean hasWatcher(final Path path);

    public abstract F stopWatchingPath(final Path path);

    public abstract F init();

    public final F extractFolder(final String folder, final String fileType, final Path output) {
        return extractFolder(folder, "", fileType, output);
    }

    public F extractFolder(final String folder, final String jarFolder, final String fileType, final Path output) {
        final Path path = output.resolve(folder);

        if (Files.exists(path)) { // do not extract if path exists.
            return (F) this;
        }

        if (Files.notExists(path)) { // create folder
            try {
                Files.createDirectories(path);
            } catch (final Exception exception) {
                exception.printStackTrace();
                //throw new CustomException("Failed to create %s".formatted(path), exception);
            }
        }

        try (final JarFile jar = new JarFile(Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI()).toFile())) {
            final Set<JarEntry> entries = jar.stream().filter(entry -> !entry.getName().endsWith(".class"))
                    .filter(entry -> !entry.getName().startsWith("META-INF"))
                    .filter(entry -> !entry.isDirectory())
                    .filter(entry -> !entry.getName().equalsIgnoreCase("velocity-plugin.json"))
                    .filter(entry -> entry.getName().startsWith(jarFolder.isBlank() ? folder : jarFolder))
                    .filter(entry -> entry.getName().endsWith(fileType))
                    .collect(Collectors.toSet());

            entries.forEach(entry -> {
                final Path target = output.resolve(parseFolder(entry.getName(), jarFolder));

                final Path parent = target.getParent();

                if (Files.notExists(parent)) {
                    try {
                        Files.createDirectories(parent);
                    } catch (final IOException exception) {
                        exception.printStackTrace();
                    }
                }

                if (Files.notExists(target)) {
                    try (final InputStream stream = jar.getInputStream(entry)) {
                        Files.copy(stream, target);
                    } catch (final IOException exception) {
                        exception.printStackTrace();
                    }
                }
            });
        } catch (final IOException | URISyntaxException exception) {
            exception.printStackTrace();
        }

        return (F) this;
    }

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

    public F extractFile(final String input) {
        return extractFile(input, entry -> entry.getName().equalsIgnoreCase(input));
    }

    public final String parseFolder(final String name, final String jarFolder) {
        return jarFolder.isBlank() ? name : name.replace("%s%s".formatted(jarFolder, "/"), "");
    }

    public Optional<JarEntry> getEntry(final JarFile jarFile, final Predicate<? super JarEntry> predicate) {
        JarEntry target = null;

        for (final JarEntry entry : Collections.list(jarFile.entries())) {
            final String entryName = entry.getName();

            if (entryName.endsWith(".class") || entryName.startsWith("META-INF")) continue;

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