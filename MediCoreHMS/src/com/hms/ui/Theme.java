package com.hms.ui;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.*;

/** Design tokens: colours, typography and global Swing defaults. */
public final class Theme {
    private Theme() {}

    public static final Color BG = new Color(0xF3F6FB), SIDEBAR = new Color(0x0B1626), SIDEBAR_HI = new Color(0x15263F),
            ACCENT = new Color(0x0EA5A0), ACCENT_DARK = new Color(0x0B8581), ACCENT_SOFT = new Color(0xE0F5F4),
            TEXT = new Color(0x0F172A), MUTED = new Color(0x64748B), BORDER = new Color(0xE2E8F0), CARD = Color.WHITE,
            DANGER = new Color(0xEF4444), WARN = new Color(0xF59E0B), OK = new Color(0x10B981),
            INFO = new Color(0x3B82F6), PURPLE = new Color(0x8B5CF6);

    private static final String FAMILY = pickFamily();

    private static String pickFamily() {
        Set<String> have = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Ubuntu", "Noto Sans", "DejaVu Sans"})
            if (have.contains(f)) return f;
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) { return new Font(FAMILY, style, 1).deriveFont(style, size); }

    public static void install() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) {}
        for (Object k : Collections.list(UIManager.getDefaults().keys()))
            if (UIManager.get(k) instanceof FontUIResource) UIManager.put(k, new FontUIResource(font(Font.PLAIN, 13f)));
        UIManager.put("ToolTip.background", SIDEBAR);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", ACCENT_SOFT);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("List.selectionBackground", ACCENT_SOFT);
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("TextArea.selectionBackground", new Color(0xB2E4E2));
        UIManager.put("TextField.selectionBackground", new Color(0xB2E4E2));
        UIManager.put("TextField.selectionForeground", TEXT);
    }
}
