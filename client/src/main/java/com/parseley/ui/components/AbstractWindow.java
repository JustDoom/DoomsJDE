package com.parseley.ui.components;

import com.parseley.Parseley;
import com.parseley.ParseleyClient;
import com.parseley.api.enums.ImageIcons;
import com.parseley.storage.StorageHolder;
import com.parseley.ui.ProjectBrowser;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jspecify.annotations.NullMarked;

import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

@NullMarked
public abstract class AbstractWindow {

    protected final StorageHolder holder;
    protected final ParseleyClient client;
    protected final Parseley parseley;
    protected final Stage stage;
    protected final Path path;

    public AbstractWindow(final ParseleyClient client, final Stage stage) {
        this.client = client;
        this.stage = stage;

        this.parseley = this.client.getParseley();
        this.holder = this.parseley.getStorageHolder();
        this.path = this.parseley.getStyleDirectory();
    }

    public abstract <T extends AbstractWindow> T init();

    public void execute(final boolean isMainMenu) {
        this.parseley.readLogo(ImageIcons.LOGO).ifPresent(logo -> this.stage.getIcons().add(logo));

        this.stage.setOnHidden(_ -> {
            this.stage.setScene(null);
        });

        if (isMainMenu) {
            return;
        }

        this.stage.setOnCloseRequest(_ -> {
            this.stage.close();

            new ProjectBrowser(this.client, new Stage()).init();
        });
    }

    public void post(final Scene scene) {
        final Path global = this.path.resolve("global.css");

        if (!Files.exists(global)) {
            return;
        }

        scene.getStylesheets().add(global.toUri().toString());
    }
}