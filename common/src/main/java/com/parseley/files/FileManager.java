package com.parseley.files;

import com.parseley.files.interfaces.AbstractCustomFile;
import com.parseley.files.interfaces.AbstractFileManager;
import com.parseley.files.types.JsonCustomFile;
import org.spongepowered.configurate.BasicConfigurationNode;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class FileManager extends AbstractFileManager<FileManager> {

    private final Map<Path, JsonCustomFile> nodes = new HashMap<>();

    public FileManager(final Path path) {
        super(path);
    }

    @Override
    public FileManager addPath(final Path path) {
        final String fileName = path.getFileName().toString();

        extractFile(fileName, entry -> entry.getName().equalsIgnoreCase(fileName));

        this.nodes.putIfAbsent(path, new JsonCustomFile(path).load());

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