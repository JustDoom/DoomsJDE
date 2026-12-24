package com.parseley.storage.v1.interfaces;

import com.parseley.storage.v1.objects.project.ProjectTab;
import org.jspecify.annotations.NullMarked;
import java.nio.file.Path;
import java.util.Map;

@NullMarked
public abstract class IStorageManager {

    public abstract void addProject(final String name, final Path projectPath);

    public abstract void removeProject(final String id);

    public abstract Map<String, ProjectTab> getProjects();

    public abstract void init();
}