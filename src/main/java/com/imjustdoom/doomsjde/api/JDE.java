package com.imjustdoom.doomsjde.api;

import com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme;
import com.imjustdoom.doomsjde.ui.panels.ProjectBrowser;
import com.parseley.Parseley;
import javax.swing.*;
import java.awt.*;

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
}