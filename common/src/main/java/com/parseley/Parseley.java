package com.parseley;

import com.parseley.files.FileManager;
import com.parseley.storage.StorageHolder;
import org.tinylog.path.DynamicSegment;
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
        this.projectsPath = this.homeDirectory.resolve("projects.json");
    }

    private StorageHolder storageHolder;
    private FileManager fileManager;

    public void init() {
        DynamicSegment.setText(this.homeDirectory.toAbsolutePath().resolve("logs").toString());

        this.fileManager = new FileManager(this.homeDirectory);
        this.fileManager.init().addPath(this.settingsPath)
                .addPath(this.workspacePath)
                .addPath(this.projectsPath);

        this.storageHolder = new StorageHolder(this);
        this.storageHolder.init();
    }

    public StorageHolder getStorageHolder() {
        return this.storageHolder;
    }

    public FileManager getFileManager() {
        return this.fileManager;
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
}