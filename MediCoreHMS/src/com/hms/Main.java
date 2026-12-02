package com.hms;

import com.hms.service.Hospital;
import com.hms.ui.LoginFrame;
import com.hms.ui.Theme;

import javax.swing.*;

/** MediCore Hospital Management System – entry point. */
public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            Hospital.get();                 // load (or seed) data before the first screen
            new LoginFrame().setVisible(true);
        });
    }
}
