package com.parseley;

import com.parseley.api.enums.ImageIcons;
import com.parseley.files.FileManager;
import com.parseley.storage.StorageHolder;
import javafx.scene.image.Image;
import org.tinylog.path.DynamicSegment;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

public class Parseley {

    private final Path styleDirectory;
    private final Path homeDirectory;
    private final Path rootDirectory;


    private final Path workspacePath;
    private final Path settingsPath;
    private final Path projectsPath;

    public Parseley() {
        this.rootDirectory = Paths.get(System.getProperty("user.home"));
        this.homeDirectory = this.rootDirectory.resolve(".jde");
        this.workspacePath = this.homeDirectory.resolve("workspace.json");
        this.settingsPath = this.homeDirectory.resolve("settings.json");
        this.projectsPath = this.homeDirectory.resolve("projects.json");
        this.styleDirectory = this.homeDirectory.resolve("styles");
    }

    private StorageHolder storageHolder;
    private FileManager fileManager;

    public void init() {
        DynamicSegment.setText(this.homeDirectory.toAbsolutePath().resolve("logs").toString());

        this.fileManager = new FileManager(this.homeDirectory);
        this.fileManager.init().addPath(this.settingsPath)
                .addPath(this.workspacePath)
                .addPath(this.projectsPath);

        this.fileManager.extractFolder("styles", ".css", this.homeDirectory);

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

    public Path getRootDirectory() {
        return this.rootDirectory;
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

    public Path getStyleDirectory() {
        return styleDirectory;
    }

    public Optional<Image> readLogo(final ImageIcons icon) {
        Image image = null;

        try (final InputStream inputStream = getClass().getClassLoader().getResourceAsStream(icon.getPath())) {
            if (inputStream != null) {
                image = new Image(inputStream);
            }
        } catch (final IOException exception) {
            exception.printStackTrace();
        }

        return Optional.ofNullable(image);
    }
}