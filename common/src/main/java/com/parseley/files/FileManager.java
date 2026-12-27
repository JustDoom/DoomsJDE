package com.parseley.files;

import com.parseley.files.interfaces.AbstractCustomFile;
import com.parseley.files.interfaces.AbstractFileManager;
import com.parseley.files.types.JsonCustomFile;
import io.methvin.watcher.DirectoryChangeListener;
import io.methvin.watcher.DirectoryWatcher;
import io.methvin.watcher.hashing.FileHasher;
import org.spongepowered.configurate.BasicConfigurationNode;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class FileManager extends AbstractFileManager<FileManager> {

    private final Map<Path, JsonCustomFile> nodes = new HashMap<>();
    private final Map<Path, DirectoryWatcher> watchers = new HashMap<>();

    public FileManager(final Path path) {
        super(path);
    }

    @Override
    public FileManager addPath(final Path path) {
        extractFile(path.getFileName().toString());

        this.nodes.putIfAbsent(path, new JsonCustomFile(path).load());

        return this;
    }

    @Override
    public FileManager watchPath(final Path path, final String extension, final DirectoryChangeListener listener) {
        try {
            final DirectoryWatcher watcher = DirectoryWatcher.builder().listener(listener).path(path).fileHasher(FileHasher.LAST_MODIFIED_TIME).build();

            watcher.watchAsync();

            this.watchers.putIfAbsent(path, watcher);
        } catch (final IOException exception) {
            exception.printStackTrace();
        }

        return this;
    }

    public boolean hasWatcher(final Path path) {
        return this.watchers.containsKey(path);
    }

    @Override
    public FileManager stopWatchingPath(final Path path) {
        if (!this.watchers.containsKey(path)) {
            return this;
        }

        try {
            this.watchers.remove(path).close();
        } catch (final IOException exception) {
            exception.printStackTrace();
        }

        return this;
    }

    @Override
    public FileManager init() {
        createDirectoryIfNeeded(this.path);

        return this;
    }

    @Override
    public Optional<BasicConfigurationNode> getConfig(final Path path) {
        return getCustomFile(path).map(AbstractCustomFile::getConfig);
    }

    @Override
    public Optional<JsonCustomFile> getCustomFile(final Path path) {
        return Optional.of(this.nodes.get(path));
    }
}