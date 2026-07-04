package com.beautyglow.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

/**
 * Shared UI style constants for consistent visual design across all panels.
 * Defines the elegant beauty studio color palette and typography.
 */
public class UIStyle {

    // Color palette - elegant beauty studio theme
    public static final Color PRIMARY_COLOR = new Color(218, 112, 140);       // Dusty rose / blush pink
    public static final Color PRIMARY_DARK = new Color(180, 85, 110);          // Darker rose for headers
    public static final Color ACCENT_COLOR = new Color(212, 175, 155);        // Soft rose gold / cream
    public static final Color BACKGROUND_COLOR = new Color(255, 250, 248);      // Soft cream white
    public static final Color PANEL_BACKGROUND = new Color(255, 255, 255);     // Pure white for panels
    public static final Color SIDEBAR_COLOR = new Color(85, 55, 65);          // Deep plum/charcoal
    public static final Color TEXT_PRIMARY = new Color(60, 40, 50);            // Dark plum for text
    public static final Color TEXT_SECONDARY = new Color(120, 90, 100);       // Muted plum
    public static final Color TEXT_LIGHT = new Color(255, 255, 255);           // White text on dark bg
    public static final Color BORDER_COLOR = new Color(230, 220, 215);         // Soft border
    public static final Color INPUT_BACKGROUND = new Color(255, 253, 252);    // Near-white input bg
    public static final Color SUCCESS_COLOR = new Color(144, 190, 144);       // Sage green
    public static final Color ERROR_COLOR = new Color(205, 92, 92);            // Muted coral red
    public static final Color TABLE_ALT_ROW = new Color(255, 248, 245);       // Alternating row

    // Typography
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font TITLE_FONT = new Font(FONT_FAMILY, Font.BOLD, 28);
    public static final Font HEADER_FONT = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font SUBHEADER_FONT = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font NORMAL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font SMALL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font BUTTON_FONT = new Font(FONT_FAMILY, Font.BOLD, 13);

    // Spacing and sizing
    public static final int PADDING_SMALL = 8;
    public static final int PADDING_MEDIUM = 15;
    public static final int PADDING_LARGE = 25;
    public static final int BORDER_RADIUS = 8;
    public static final int TABLE_ROW_HEIGHT = 35;
    public static final int BUTTON_HEIGHT = 36;

    // Insets
    public static final Insets FIELD_INSETS = new Insets(6, 8, 6, 8);
    public static final Insets PANEL_INSETS = new Insets(15, 15, 15, 15);
    public static final Insets BUTTON_INSETS = new Insets(8, 16, 8, 16);

    // Table column widths
    public static final int ID_COLUMN_WIDTH = 80;
    public static final int NAME_COLUMN_WIDTH = 150;
    public static final int ACTION_COLUMN_WIDTH = 100;
}
