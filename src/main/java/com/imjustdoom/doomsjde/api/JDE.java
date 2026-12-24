package com.imjustdoom.doomsjde.api;

import com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme;
import com.parseley.Parseley;
import com.parseley.storage.StorageManager;
import com.parseley.storage.objects.Settings;
import com.imjustdoom.doomsjde.api.enums.ImageIcons;
import com.imjustdoom.doomsjde.ui.panels.ProjectBrowser;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public final class JDE {

    private final Parseley parseley;

    public JDE() {
        this.parseley = new Parseley();
    }

    private StorageManager storageManager;
    private Settings settings;

    public void init() {
        this.parseley.init();

        this.storageManager = this.parseley.getStorageManager();

        this.settings = this.storageManager.getSettings();

        FlatDraculaIJTheme.setup();

        final String selectedFont = "JetBrains Mono"; // Will hook this up to settings later
        boolean hasFont = false;
        String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String f : fonts) {
            if (f.equals(selectedFont)) {
                hasFont = true;
                break;
            }
        }

        if (!hasFont) {
            JOptionPane.showMessageDialog(null, "Unable to find the font '" + selectedFont + "', a default font will be used.");
        }

        UIManager.put("defaultFont", new Font(selectedFont, Font.PLAIN, 14));

        SwingUtilities.invokeLater(() -> new ProjectBrowser(this).init().setVisible(true));
    }

    public Optional<BufferedImage> readLogo(final ImageIcons icon) {
        BufferedImage image = null;

        try (final InputStream inputStream = getClass().getClassLoader().getResourceAsStream(icon.getPath() + ".png")) {
            if (inputStream != null) {
                image = ImageIO.read(inputStream);
            }
        } catch (final IOException exception) {
            exception.printStackTrace();
        }

        return Optional.ofNullable(image);
    }

    public Parseley getParseley() {
        return this.parseley;
    }

    public StorageManager getStorageManager() {
        return this.parseley.getStorageManager();
    }

    public Settings getSettings() {
        return this.settings;
    }
}