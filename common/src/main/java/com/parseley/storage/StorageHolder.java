package com.parseley.storage;

import com.parseley.Parseley;
import com.parseley.files.FileManager;
import com.parseley.storage.objects.ClientSettings;
import com.parseley.storage.objects.project.Project;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StorageHolder {

    private final FileManager fileManager;
    private final Parseley parseley;
    private final Path projectPath;

    public StorageHolder(final Parseley parseley) {
        this.fileManager = parseley.getFileManager();
        this.projectPath = parseley.getProjectsPath();
        this.parseley = parseley;
    }

    private ClientSettings settings;

    public void addProject(final String projectName, final Path projectPath) {
        this.fileManager.getCustomFile(this.projectPath).ifPresent(config -> {
            final BasicConfigurationNode configuration = config.getConfig();

            if (configuration.hasChild(projectName)) { // already exists, //todo() open project maybe?
                return;
            }

            try {
                final Project project = new Project();

                project.projectPath = projectPath.toAbsolutePath().toString();
                project.projectName = projectName;

                configuration.node(projectName).set(Project.class, new Project());
            } catch (final SerializationException exception) {
                exception.printStackTrace();
            }

            /*config.write(projectPath.toAbsolutePath(), projectName, "project_path");
            config.write(projectName, projectName, "project_name");
            config.write("", projectName, "last_file");

            config.write(512, projectName, "resolution", "height");
            config.write(512, projectName, "resolution", "width");*/

            config.save();
        });
    }

    public void addLastFile(final String projectName, final String fileName) {
        this.fileManager.getCustomFile(this.projectPath).ifPresent(config -> {
            final BasicConfigurationNode configuration = config.getConfig();

            if (!configuration.hasChild(projectName)) { // doesn't exist.
                return;
            }

            config.write(fileName, projectName, "last_file");

            config.save();
        });
    }

    public void removeProject(final String projectName) {
        this.fileManager.getCustomFile(this.projectPath).ifPresent(config -> {
            final BasicConfigurationNode configuration = config.getConfig();

            if (!configuration.hasChild(projectName)) { // doesn't exist.
                return;
            }

            configuration.removeChild(projectName); // yeet

            config.save();
        });
    }

    public Project getProject(final String name) {
        final List<Project> projects = new ArrayList<>();

        this.fileManager.getConfig(this.projectPath).ifPresent(config -> {
            if (!config.hasChild(name)) {
                return;
            }

            try {
                projects.add(config.node(name).get(Project.class));
            } catch (final SerializationException exception) {
                exception.printStackTrace();
            }
        });

        return projects.getFirst();
    }

    public Map<String, Project> getProjects() {
        final Map<String, Project> tabs = new HashMap<>();

        if (!Files.exists(this.projectPath)) {
            return tabs;
        }

        if (this.fileManager.isEmpty(this.projectPath)) {
            return tabs;
        }

        this.fileManager.getConfig(this.projectPath).ifPresent(config -> {
            for (Map.Entry<Object, BasicConfigurationNode> entries : config.childrenMap().entrySet()) {
                final String name = entries.getKey().toString();

                try {
                    tabs.put(name, entries.getValue().get(Project.class));
                } catch (final SerializationException exception) {
                    exception.printStackTrace();
                }
            }
        });

        return tabs;
    }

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