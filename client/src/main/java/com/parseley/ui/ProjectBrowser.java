package com.parseley.ui;

import com.parseley.ParseleyClient;
import com.parseley.storage.objects.project.ProjectButton;
import com.parseley.ui.components.AbstractWindow;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.tinylog.Logger;

public class ProjectBrowser extends AbstractWindow {

    public ProjectBrowser(final ParseleyClient client, final Stage stage) {
        super(client, stage);
    }

    public ProjectBrowser init() {
        super.execute();

        final BorderPane root = new BorderPane();

        final BorderPane navigation = new BorderPane();

        final Button button = new ProjectButton()
                .withMaxHeight(32)
                .withMaxWidth(32)
                .withBackground("transparent")
                .withText("⚙")
                .withMargin(new Insets(10))
                .withAction(_ -> {
                    Logger.warn("This is the settings button!");
                })
                .withId("settings")
                .build();

        navigation.setBottom(button);

        navigation.setPrefWidth(150);

        root.setLeft(navigation);
        root.setRight(
                new Pane(
                        new Label("This is the right.")
                )
        );

        root.setCenter(new Separator(Orientation.VERTICAL));

        this.stage.setTitle("Welcome to Parseley!");

        this.stage.setMaxHeight(512);
        this.stage.setMinWidth(512);

        final Scene scene = new Scene(root, 512, 512);

        super.post(scene);

        this.stage.setScene(scene);

        this.stage.show();

        return this;
    }
}