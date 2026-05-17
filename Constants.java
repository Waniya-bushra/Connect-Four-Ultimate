package utils;

import java.awt.Color;
import java.awt.Font;

public final class Constants {
    private Constants() {}

    public static final int ROWS = 6;
    public static final int COLS = 7;
    public static final int CELL_SIZE = 95;
    public static final int DISC_PADDING = 8;

    public static final int WINDOW_WIDTH  = 1000;
    public static final int WINDOW_HEIGHT = 800;

    public static final int EMPTY      = 0;
    public static final int PLAYER_ONE = 1;
    public static final int PLAYER_TWO = 2;

    public static final int ANIMATION_DELAY_MS = 12;
    public static final int AI_EASY   = 1;
    public static final int AI_MEDIUM = 4;
    public static final int AI_HARD   = 7;

    public static final int SERIES_NONE = 0;
    public static final int SERIES_BO3  = 3;
    public static final int SERIES_BO5  = 5;

    // Dark
    public static final Color DARK_BG     = new Color(10, 12, 20);
    public static final Color DARK_BOARD  = new Color(18, 22, 40);
    public static final Color DARK_CELL   = new Color(6, 8, 16);
    public static final Color DARK_P1     = new Color(255, 70, 90);
    public static final Color DARK_P2     = new Color(255, 210, 50);
    public static final Color DARK_ACCENT = new Color(60, 120, 255);
    public static final Color DARK_TEXT   = new Color(220, 228, 255);

    // Neon
    public static final Color NEON_BG     = new Color(3, 3, 12);
    public static final Color NEON_BOARD  = new Color(6, 6, 24);
    public static final Color NEON_CELL   = new Color(2, 2, 8);
    public static final Color NEON_P1     = new Color(0, 255, 180);
    public static final Color NEON_P2     = new Color(255, 0, 128);
    public static final Color NEON_ACCENT = new Color(130, 80, 255);
    public static final Color NEON_TEXT   = new Color(200, 255, 240);

    // Classic
    public static final Color CLASSIC_BG     = new Color(20, 50, 110);
    public static final Color CLASSIC_BOARD  = new Color(15, 42, 95);
    public static final Color CLASSIC_CELL   = new Color(6, 16, 50);
    public static final Color CLASSIC_P1     = new Color(220, 40, 40);
    public static final Color CLASSIC_P2     = new Color(245, 225, 30);
    public static final Color CLASSIC_ACCENT = new Color(255, 255, 255);
    public static final Color CLASSIC_TEXT   = new Color(255, 255, 255);

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 52);
    public static final Font FONT_BUTTON  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_STATUS  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_COL_NUM = new Font("Segoe UI", Font.BOLD, 13);
}
