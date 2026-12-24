package com.parseley.files.interfaces;

import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.jackson.JacksonConfigurationLoader;
import org.spongepowered.configurate.serialize.SerializationException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public abstract class AbstractCustomFile {

    protected @Nullable BasicConfigurationNode configuration;
    protected @Nullable JacksonConfigurationLoader loader;

    protected final Path path;

    public AbstractCustomFile(final Path path) {
        this.path = path;
    }

    public abstract BasicConfigurationNode loadConfig() throws IOException;

    public abstract void saveConfig() throws IOException;

    public abstract <V> void write(final V value, final Object... args);

    public abstract <V> V read(final V value, final Object... args);

    public <C> C load() {
        this.configuration = CompletableFuture.supplyAsync(() -> {
            try {
                return loadConfig();
            } catch (final IOException exception) {
                throw new RuntimeException("Failed to load file %s".formatted(this.path), exception);
            }
        }).join();

        return (C) this;
    }

    public void save() {
        CompletableFuture.runAsync(() -> {
            try {
                saveConfig();
            } catch (final IOException exception) {
                throw new RuntimeException("Failed to save file %s".formatted(this.path), exception);
            }
        });
    }

    public BasicConfigurationNode getConfig() {
        if (this.configuration == null) {
            throw new RuntimeException("No configuration found.");
        }

        return this.configuration;
    }

    public List<String> getStringList(final List<String> defaultValue, final Object... path) {
        final BasicConfigurationNode node = getConfig().node(path);

        try {
            final List<String> list = node.getList(String.class);

            if (list != null) {
                return list;
            }

            return defaultValue;
        } catch (final SerializationException exception) {
            return List.of();
        }
    }

    public List<String> getStringList(final Object... path) {
        return getStringList(List.of(), path);
    }
}