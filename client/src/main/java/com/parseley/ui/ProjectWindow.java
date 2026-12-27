package com.parseley.ui;

import com.parseley.ParseleyClient;
import com.parseley.storage.objects.project.Project;
import com.parseley.ui.components.AbstractWindow;
import com.parseley.ui.reusable.ProjectButton;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class ProjectWindow extends AbstractWindow {

    private final Project project;

    public ProjectWindow(final ParseleyClient client, final Project project, final Stage stage) {
        super(client, stage);

        this.project = project;
    }

    @Override
    public @NonNull final ProjectWindow init() {
        super.execute(false);

        final VBox box = new VBox();

        final Path path = Paths.get(this.project.projectPath);

        try (final Stream<Path> paths = Files.list(path)) {
            for (final Path index : paths.toList()) {
                box.getChildren().add(
                        new ProjectButton().withText(index.getFileName().toString()).build()
                );
            }
        } catch (final IOException exception) {
            exception.printStackTrace();
        }

        final Scene scene = new Scene(box);

        this.stage.setScene(scene);

        this.stage.setTitle("Parseley | %s".formatted(this.project.projectName));

        this.stage.setMinHeight(1024);
        this.stage.setMinWidth(1024);

        this.stage.show();

        return this;
    }
}