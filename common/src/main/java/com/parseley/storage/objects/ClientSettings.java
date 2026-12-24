package com.parseley.storage.objects;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public class ClientSettings {

    public int zoomLevel = 14;
    public int marginLinePosition = 80;
    public boolean visibleWhitespace = false;

    // dark;light;system
    public String theme = "system";

}