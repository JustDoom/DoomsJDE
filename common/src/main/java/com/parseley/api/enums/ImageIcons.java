package com.parseley.api.enums;

import org.jspecify.annotations.NullMarked;

@NullMarked
public enum ImageIcons {

    LOGO("assets/icon.png");

    private final String path;

    ImageIcons(final String path) {
        this.path = path;
    }

    public final String getPath() {
        return this.path;
    }
}