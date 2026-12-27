package com.parseley.ui.reusable;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Optional;

@NullMarked
public final class ProjectMenu {

    private final ContextMenu contextMenu = new ContextMenu();

    private @Nullable Button button = null;

    public ProjectMenu addItem(final MenuItem item, final EventHandler<ActionEvent> event) {
        item.setOnAction(event);

        this.contextMenu.getItems().add(item);

        return this;
    }

    public void setButton(final Button button) {
        this.button = button;
    }

    public Optional<Button> getButton() {
        return Optional.ofNullable(this.button);
    }

    public ContextMenu getContextMenu() {
        return this.contextMenu;
    }
}