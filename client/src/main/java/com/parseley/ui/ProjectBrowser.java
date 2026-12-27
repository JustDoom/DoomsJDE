package com.parseley.ui;

import com.parseley.ParseleyClient;
import com.parseley.storage.objects.project.Project;
import com.parseley.ui.components.AbstractWindow;
import com.parseley.ui.reusable.ProjectButton;
import com.parseley.ui.reusable.ProjectMenu;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.tinylog.Logger;
import java.io.File;

public class ProjectBrowser extends AbstractWindow {

    public ProjectBrowser(final ParseleyClient client, final Stage stage) {
        super(client, stage);
    }

    @Override
    public @NonNull final ProjectBrowser init() {
        super.execute(true);

        final BorderPane root = new BorderPane();

        final BorderPane navigation = new BorderPane();

        final Button button = new ProjectButton()
                .withMaxHeight(32)
                .withMaxWidth(32)
                .withBackground("transparent")
                .withIcon(MaterialDesignC.COG, 16)
                .withMargin(new Insets(10))
                .withAction(_ -> Logger.warn("This is the settings button!"))
                .withId("settings")
                .build();

        navigation.setBottom(button);

        navigation.setPrefWidth(50);

        root.setLeft(navigation);

        final BorderPane rightPane = new BorderPane();

        final VBox box = new VBox();

        final int MAX_BUTTON_HEIGHT = 40;

        rightPane.setTop(new ProjectButton()
                .withText("Select Project")
                .withAction(_ -> {
                    final DirectoryChooser chooser = new DirectoryChooser();

                    chooser.setInitialDirectory(this.parseley.getRootDirectory().toFile());

                    chooser.setTitle("Project Browser");

                    final File file = chooser.showDialog(this.stage);

                    if (file == null) {
                        //todo() send message

                        return;
                    }

                    final String fileName = file.getName();

                    if (this.holder.hasProject(fileName)) {
                        //todo() send message

                        return;
                    }

                    this.holder.addProject(
                            fileName,
                            file.toPath()
                    );

                    final Project project = this.holder.getProject(fileName);

                    final Button projectButton = new ProjectButton()
                            .withText("%s - %s".formatted(project.projectName, project.projectPath))
                            .withAction(event -> {
                                if (event.getButton() == MouseButton.PRIMARY) {
                                    this.stage.close();

                                    new ProjectWindow(this.client, project, this.stage).init();
                                }
                            })
                            .withMaxHeight(MAX_BUTTON_HEIGHT)
                            .withPrefHeight(MAX_BUTTON_HEIGHT)
                            .withContextMenu(new ProjectMenu())
                            .build(index -> {
                                index.addItem(
                                        new MenuItem("Delete"),
                                        _ -> {
                                            this.holder.removeProject(project.projectName);

                                            index.getButton().ifPresent(slot -> {
                                                box.getChildren().remove(slot);
                                            });
                                        }
                                );
                            });

                    box.getChildren().add(projectButton);
                })
                .build());

        this.holder.getProjects().forEach((_, project) -> {
            final Button projectButton = new ProjectButton()
                    .withText("%s - %s".formatted(project.projectName, project.projectPath))
                    .withAction(event -> {
                        if (event.getButton() == MouseButton.PRIMARY) {
                            this.stage.close();

                            new ProjectWindow(this.client, project, this.stage).init();
                        }
                    })
                    .withMaxHeight(MAX_BUTTON_HEIGHT)
                    .withPrefHeight(MAX_BUTTON_HEIGHT)
                    .withContextMenu(new ProjectMenu())
                    .build(index -> {
                        index.addItem(
                                new MenuItem("Delete"),
                                _ -> {
                                    this.holder.removeProject(project.projectName);

                                    index.getButton().ifPresent(slot -> {
                                        box.getChildren().remove(slot);
                                    });
                                }
                        );
                    });

            box.getChildren().add(projectButton);
        });

        box.setAlignment(Pos.TOP_CENTER);

        rightPane.setCenter(box);

        rightPane.setMinWidth(300);

        root.setRight(rightPane);

        root.setCenter(new Separator(Orientation.VERTICAL));

        this.stage.setTitle("Welcome to Parseley!");
        this.stage.setMinHeight(650);
        this.stage.setMinWidth(800);

        final Scene scene = new Scene(root, 512, 512);

        super.post(scene);

        this.stage.setScene(scene);
        //this.stage.initStyle(StageStyle.EXTENDED);

        this.stage.show();

        return this;
    }
}