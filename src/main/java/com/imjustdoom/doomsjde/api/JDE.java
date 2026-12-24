package com.imjustdoom.doomsjde.api;

import com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme;
import com.imjustdoom.doomsjde.ui.panels.ProjectBrowser;
import com.parseley.Parseley;
import com.imjustdoom.doomsjde.api.enums.ImageIcons;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public final class JDE extends Parseley {

    @Override
    public void init() {
        super.init();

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
}