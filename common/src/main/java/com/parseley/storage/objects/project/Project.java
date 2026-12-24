package com.parseley.storage.objects.project;

import com.parseley.storage.objects.project.resolution.ProjectResolution;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public class Project {

    @Setting("project_name")
    public String projectName = "";

    @Setting("project_path")
    public String projectPath = "";

    @Setting("last_file")
    public String lastFile = "";

    @Setting("resolution")
    public ProjectResolution resolution = new ProjectResolution();

}