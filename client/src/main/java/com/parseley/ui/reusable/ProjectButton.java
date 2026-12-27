package com.parseley.ui.reusable;

import javafx.css.StyleableProperty;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Paint;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;
import java.util.function.Consumer;

@NullMarked
public final class ProjectButton {

    private EventHandler<MouseEvent> event = _ -> {};

    private double maxWidth = 0.0;

    private double prefHeight = 0.0;
    private double minHeight = 0.0;
    private double maxHeight = 0.0;

    private Background background = Background.EMPTY;
    private Insets margin = Insets.EMPTY;

    private @Nullable ProjectMenu contextMenu = null;
    private @Nullable FontIcon icon = null;

    private String text = "";
    private String id = "button";

    public ProjectButton withBackground(final String value) {
        this.background = Background.fill(Paint.valueOf(value));

        return this;
    }

    public ProjectButton withContextMenu(final ProjectMenu contextMenu) {
        this.contextMenu = contextMenu;

        return this;
    }

    public ProjectButton withIcon(final Ikon icon, final int size) {
        this.icon = FontIcon.of(icon, size);

        return this;
    }

    public ProjectButton withMargin(final Insets margin) {
        this.margin = margin;

        return this;
    }

    public ProjectButton withText(final String text) {
        this.text = text;

        return this;
    }

    public ProjectButton withMaxWidth(final double maxWidth) {
        this.maxWidth = maxWidth;

        return this;
    }

    public ProjectButton withMaxHeight(final double maxHeight) {
        this.maxHeight = maxHeight;

        return this;
    }

    public ProjectButton withPrefHeight(final double prefHeight) {
        this.prefHeight = prefHeight;

        return this;
    }

    public ProjectButton withMinHeight(final double minHeight) {
        this.minHeight = minHeight;

        return this;
    }

    public ProjectButton withAction(final EventHandler<MouseEvent> event) {
        this.event = event;

        return this;
    }

    public ProjectButton withId(final String id) {
        this.id = id;

        return this;
    }

    public Button build(final Consumer<ProjectMenu> consumer) {
        final Button button = new Button();

        button.setOnMouseClicked(this.event);

        if (!this.text.isEmpty()) {
            button.setText(this.text);
        }

        if (this.maxWidth > 0.0) {
            button.setMaxWidth(this.maxWidth);
        }

        if (this.maxHeight > 0.0) {
            button.setMaxHeight(this.maxHeight);
        }

        if (this.minHeight > 0.0) {
            button.setMinHeight(this.minHeight);
        }

        if (this.prefHeight > 0.0) {
            button.setPrefHeight(this.prefHeight);
        }

        if (this.background != Background.EMPTY) {
            button.setBackground(this.background);
        }

        if (this.margin != Insets.EMPTY) {
            BorderPane.setMargin(button, this.margin);
        }

        if (this.icon != null) {
            final StyleableProperty styleable = (StyleableProperty) button.graphicProperty();

            styleable.applyStyle(null, this.icon);
        }

        if (this.contextMenu != null) {
            this.contextMenu.setButton(button);

            consumer.accept(this.contextMenu);

            button.setContextMenu(this.contextMenu.getContextMenu());
        }

        button.setFocusTraversable(false);

        button.setId(this.id);

        return button;
    }

    public Button build() {
        return build(_ -> {});
    }
}