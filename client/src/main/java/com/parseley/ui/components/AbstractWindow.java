package com.parseley.ui.components;

import com.parseley.Parseley;
import com.parseley.ParseleyClient;
import com.parseley.api.enums.ImageIcons;
import com.parseley.files.FileManager;
import com.parseley.storage.StorageHolder;
import com.parseley.ui.ProjectBrowser;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jspecify.annotations.NullMarked;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

@NullMarked
public abstract class AbstractWindow {

    protected final StorageHolder holder;
    protected final ParseleyClient client;
    protected final FileManager fileManager;
    protected final Parseley parseley;
    protected final Stage stage;
    protected final Path path;

    public AbstractWindow(final ParseleyClient client, final Stage stage) {
        this.client = client;
        this.stage = stage;

        this.parseley = this.client.getParseley();
        this.holder = this.parseley.getStorageHolder();
        this.path = this.parseley.getStyleDirectory();
        this.fileManager = this.parseley.getFileManager();
    }

    public abstract <T extends AbstractWindow> T init();

    public void execute(final boolean isMainMenu) {
        this.parseley.readLogo(ImageIcons.LOGO).ifPresent(logo -> this.stage.getIcons().add(logo));

        this.stage.setOnHidden(_ -> this.stage.setScene(null));

        if (isMainMenu) {
            return;
        }

        this.stage.setOnCloseRequest(_ -> {
            this.stage.close();

            new ProjectBrowser(this.client, new Stage()).init();
        });
    }

    public void post(final Scene scene) {
        if (!this.fileManager.hasWatcher(this.path)) {
            try {
                Files.walkFileTree(this.path, new SimpleFileVisitor<>() {
                    @Override
                    public FileVisitResult visitFile(final Path path, final BasicFileAttributes attributes) {
                        final String fileName = path.getFileName().toString();

                        if (!fileName.endsWith(".css")) {
                            return FileVisitResult.CONTINUE;
                        }

                        final String uri = path.toUri().toString();

                        scene.getStylesheets().add(uri);

                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (final IOException exception) {
                exception.printStackTrace();
            }
        }

        this.fileManager.watchPath(this.path, ".css", event -> {
            final Path context = event.path();

            final String fileName = context.getFileName().toString();

            if (!fileName.endsWith(".css")) {
                return;
            }

            final String uri = context.toUri().toString();

            switch (event.eventType()) {
                case MODIFY, CREATE -> {
                    scene.getStylesheets().remove(uri);
                    scene.getStylesheets().add(uri);
                }
                default -> {}
            }
        });
    }

    public void close() {
        this.stage.close();
    }
}