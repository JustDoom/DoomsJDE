package com.parseley;

import com.parseley.storage.StorageManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Parseley {

    private final Path homeDirectory;
    private final Path workspacePath;
    private final Path settingsPath;
    private final Path projectsPath;

    public Parseley() {
        this.homeDirectory = Paths.get(System.getProperty("user.home")).resolve(".jde");
        this.workspacePath = this.homeDirectory.resolve("workspace.json");
        this.settingsPath = this.homeDirectory.resolve("settings.json");
        this.projectsPath = this.homeDirectory.resolve("workspace.json");
    }

    private StorageManager storageManager;

    public void init() {
        createDirectoryIfNeeded(this.homeDirectory);
        createFileIfNeeded(this.workspacePath);
        createFileIfNeeded(this.settingsPath);
        createFileIfNeeded(this.projectsPath);

        this.storageManager = new StorageManager(this);
        this.storageManager.init();
    }

    public StorageManager getStorageManager() {
        return this.storageManager;
    }

    public Path getHomeDirectory() {
        return this.homeDirectory;
    }

    public Path getWorkspacePath() {
        return this.workspacePath;
    }

    public Path getProjectsPath() {
        return this.projectsPath;
    }

    public Path getSettingsPath() {
        return this.settingsPath;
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