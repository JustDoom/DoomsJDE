package com.parseley.files.types;

import com.parseley.files.interfaces.AbstractCustomFile;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.jackson.JacksonConfigurationLoader;
import org.spongepowered.configurate.serialize.SerializationException;
import java.io.IOException;
import java.nio.file.Path;

public class JsonCustomFile extends AbstractCustomFile {

    public JsonCustomFile(final Path path) {
        super(path);

        final JacksonConfigurationLoader.Builder builder = JacksonConfigurationLoader.builder().path(this.path);

        this.loader = builder.build();
    }

    @Override
    public <V> void write(final V value, final Object... args) {
        if (this.configuration == null) {
            throw new IllegalStateException("Configuration is null!");
        }

        try {
            this.configuration.node(args).set(value);
        } catch (final SerializationException exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public <V> V read(final V value, final Object... args) {
        if (this.configuration == null) {
            throw new IllegalStateException("Configuration is null!");
        }

        try {
            return (V) this.configuration.node(args).get(value.getClass(), value);
        } catch (final SerializationException exception) {
            exception.printStackTrace();
        }

        return value;
    }

    @Override
    public BasicConfigurationNode loadConfig() throws IOException {
        if (this.loader == null) {
            throw new IOException("The configuration loader has not been initialized.");
        }

        return this.loader.load();
    }

    @Override
    public void saveConfig() throws IOException {
        if (this.loader == null) {
            throw new IOException("The configuration loader has not been initialized.");
        }

        this.loader.save(this.configuration);
    }
}