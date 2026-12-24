package com.parseley.storage.v1;

import com.parseley.Parseley;
import com.parseley.storage.v1.interfaces.IStorageManager;
import com.parseley.storage.v1.objects.WorkspaceState;
import com.parseley.storage.v1.objects.project.ProjectTab;
import org.jspecify.annotations.NullMarked;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import java.nio.file.Files;
import java.nio.file.Path;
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

    public StorageManager(final Parseley parseley) {
        this.parseley = parseley;

        this.workspacePath = this.parseley.getWorkspacePath();
        this.projectsPath = this.parseley.getProjectsPath();
    }

    @Override
    public void addProject(final String name, final Path projectPath) {
        init();

        final Map<String, ProjectTab> projects = new HashMap<>(getProjects());

        final ProjectTab project = new ProjectTab();

        project.projectName = name;
        project.projectPath = projectPath.toAbsolutePath().toString();

        projects.put(name, project);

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
}