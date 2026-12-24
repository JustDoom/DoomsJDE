package com.parseley.storage;

import com.parseley.Parseley;
import com.parseley.files.FileManager;
import com.parseley.storage.objects.ClientSettings;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.serialize.SerializationException;

public final class StorageHolder {

    private final FileManager fileManager;
    private final Parseley parseley;

    public StorageHolder(final Parseley parseley) {
        this.fileManager = parseley.getFileManager();
        this.parseley = parseley;
    }

    private ClientSettings settings;

    public void init() {
        this.fileManager.getConfig(this.parseley.getSettingsPath()).ifPresentOrElse(config -> {
            try {
                this.settings = config.get(ClientSettings.class);
            } catch (final SerializationException exception) {
                exception.printStackTrace();
            }
        }, () -> {
            this.settings = new ClientSettings();
        });
    }

    public void save() {
        this.fileManager.getCustomFile(this.parseley.getSettingsPath()).ifPresent(config -> {
            try {
                config.getConfig().set(ClientSettings.class, this.settings);

                config.save();
            } catch (final SerializationException exception) {
                exception.printStackTrace();
            }
        });
    }

    public @NonNull ClientSettings getSettings() {
        return this.settings;
    }
}