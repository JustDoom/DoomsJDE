package com.parseley.storage;

import com.parseley.Parseley;
import com.parseley.storage.interfaces.IStorageManager;
import com.parseley.storage.objects.Settings;
import com.parseley.storage.objects.WorkspaceState;
import com.parseley.storage.objects.project.ProjectTab;
import org.jspecify.annotations.NullMarked;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@NullMarked
public class StorageManager extends IStorageManager {

    private final JsonMapper instance = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build();

    private final Parseley parseley;
    private final Path workspacePath;
    private final Path projectsPath;
    private final Path settingsPath;

    public StorageManager(final Parseley parseley) {
        this.parseley = parseley;

        this.workspacePath = this.parseley.getWorkspacePath();
        this.projectsPath = this.parseley.getProjectsPath();
        this.settingsPath = this.parseley.getSettingsPath();
    }

    @Override
    public void addProject(final String name, final Path projectPath) {
        init();

        final Map<String, ProjectTab> projects = new HashMap<>(getProjects());

        final ProjectTab project = new ProjectTab();

        project.projectName = name;
        project.projectPath = projectPath.toAbsolutePath().toString();

        projects.put(Instant.ofEpochMilli(Instant.now().toEpochMilli()).toString(), project);

        this.instance.writeValue(this.projectsPath, projects);
    }

    @Override
    public void removeProject(final String id) {

    }

    @Override
    public Map<String, ProjectTab> getProjects() {
        if (!Files.exists(this.projectsPath)) {
            return Collections.emptyMap();
        }

        if (this.parseley.isEmpty(this.projectsPath)) {
            return Collections.emptyMap();
        }

        return this.instance.readValue(this.projectsPath, new TypeReference<>() {});
    }

    @Override
    public void init() {

    }

    public Map<String, WorkspaceState> getAllWorkspaceData() {
        if (!Files.exists(this.workspacePath)) {
            return Collections.emptyMap();
        }

        if (this.parseley.isEmpty(this.workspacePath)) {
            return Collections.emptyMap();
        }

        return this.instance.readValue(this.workspacePath, new TypeReference<>() {});
    }

    public void addWorkspaceState(String project, WorkspaceState workspaceState) {
        init();

        final Map<String, WorkspaceState> workspaceData = new HashMap<>(getAllWorkspaceData());
        workspaceData.put(project, workspaceState);

        this.instance.writeValue(this.workspacePath, workspaceData);
    }

    public Settings getSettings() {
        if (!Files.exists(this.settingsPath)) {
            return new Settings();
        }

        if (this.parseley.isEmpty(this.settingsPath)) {
            return new Settings();
        }

        return this.instance.readValue(this.settingsPath, Settings.class);
    }

    public void setSettings(Settings settings) {
        init();

        this.instance.writeValue(this.settingsPath, settings);
    }
}