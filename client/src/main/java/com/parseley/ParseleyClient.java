package com.parseley;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import atlantafx.base.theme.ThemeManager;
import com.parseley.storage.objects.ClientSettings;
import com.parseley.ui.ProjectBrowser;
import fr.brouillard.oss.cssfx.CSSFX;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class ParseleyClient extends Application {

    private final Parseley parseley;

    public ParseleyClient() {
        this.parseley = new Parseley();
    }

    @Override
    public void init() {
        CSSFX.start();

        this.parseley.init();
    }

    @Override
    public void start(final Stage stage) {
        Platform.setImplicitExit(false);

        final ClientSettings settings = this.parseley.getStorageHolder().getSettings();

        switch (settings.theme) {
            case "dark" -> ThemeManager.instance().setTheme(new PrimerDark());
            case "light" -> ThemeManager.instance().setTheme(new PrimerLight());
            case "system" -> ThemeManager.useDefault();
        }

        new ProjectBrowser(this, stage).init();
    }

    public Parseley getParseley() {
        return this.parseley;
    }
}