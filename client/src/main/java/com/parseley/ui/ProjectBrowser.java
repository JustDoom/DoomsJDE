package com.parseley.ui;

import com.parseley.ParseleyClient;
import com.parseley.api.enums.ImageIcons;
import com.parseley.storage.objects.project.Project;
import com.parseley.ui.components.AbstractWindow;
import com.parseley.ui.reusable.ProjectButton;
import com.parseley.ui.reusable.ProjectMenu;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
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

        this.stage.initStyle(StageStyle.EXTENDED);

        final HeaderBar header = new HeaderBar();

        final Label title = new Label("Welcome to Parseley!");

        this.parseley.readLogo(ImageIcons.LOGO).ifPresent(logo -> { //todo() move to css file
            final ImageView view = new ImageView(logo);

            view.setFitHeight(18);
            view.setFitHeight(18);
            view.setPreserveRatio(true);

            title.setGraphic(view);
        });

        title.setPadding(new Insets(5));

        header.setLeft(title);

        final Separator separator = new Separator(Orientation.HORIZONTAL);
        separator.setValignment(VPos.TOP);
        separator.setPadding(Insets.EMPTY);

        final VBox topContainer = new VBox(header, separator);

        final BorderPane eastPane = new BorderPane();
        final BorderPane westPane = new BorderPane();
        final BorderPane root = new BorderPane();

        root.setTop(topContainer);

        final Button button = new ProjectButton()
                .withMaxHeight(32)
                .withMaxWidth(32)
                .withBackground("transparent")
                .withIcon(MaterialDesignC.COG, 16)
                .withMargin(new Insets(10))
                .withAction(_ -> Logger.warn("This is the settings button!"))
                .withId("settings")
                .build();

        eastPane.setPrefWidth(200);
        eastPane.setMaxWidth(Region.USE_PREF_SIZE);
        eastPane.setPrefHeight(650);

        eastPane.setBottom(button);

        final HBox eastContainer = new HBox(eastPane, new Separator(Orientation.VERTICAL));

        final VBox parentContainer = new VBox();
        final VBox projectContainer = new VBox();
        final HBox container = new HBox();

        container.getChildren().add(new ProjectButton().withMaxHeight(12).withAction(_ -> {

        }).withText("New Project").build());
        container.getChildren().add(new ProjectButton().withMaxHeight(12).withAction(_ -> {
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

            projectContainer.getChildren().add(buildButton(project, 40, projectContainer));
        }).withText("Open Project").build());
        container.getChildren().add(new ProjectButton().withMaxHeight(12).withAction(_ -> {

        }).withText("Clone Repository").build());

        container.setPadding(new Insets(15));
        container.setSpacing(10.0);
        container.setStyle("-fx-font-size: 14px;");

        parentContainer.setFillWidth(false);

        parentContainer.getChildren().add(container);

        populate(40, projectContainer);

        parentContainer.getChildren().add(projectContainer);

        westPane.setLeft(parentContainer);

        root.setLeft(eastContainer);
        root.setRight(westPane);

        this.stage.setTitle("Welcome to Parseley!");

        this.stage.setMinHeight(650);
        this.stage.setMinWidth(800);

        final Scene scene = new Scene(root, 512, 512);

        super.post(scene);

        this.stage.setScene(scene);

        this.stage.show();

        return this;
    }

    public Button buildButton(final Project project, final int height, final Pane pane) {
        return new ProjectButton()
                .withText("%s - %s".formatted(project.projectName, project.projectPath))
                .withAction(event -> {
                    if (event.getButton() == MouseButton.PRIMARY) {
                        this.close();

                        new ProjectWindow(this.client, project, this.stage).init();
                    }
                })
                .withMaxHeight(height)
                .withPrefHeight(height)
                .withContextMenu(new ProjectMenu())
                .build(index -> {
                    index.addItem(
                            new MenuItem("Delete"),
                            _ -> {
                                this.holder.removeProject(project.projectName);

                                index.getButton().ifPresent(slot -> {
                                    pane.getChildren().remove(slot);
                                });
                            }
                    );
                });
    }

    public void populate(final int height, final Pane pane) {
        this.holder.getProjects().forEach((_, project) -> {
            pane.getChildren().add(buildButton(project, height, pane));
        });
    }
}