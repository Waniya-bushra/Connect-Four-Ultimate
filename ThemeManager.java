package utils;
import java.awt.Color;

public class ThemeManager {
    public enum Theme { DARK, NEON, CLASSIC }
    private static Theme current = Theme.DARK;

    public static void setTheme(Theme t) { current = t; }
    public static Theme getTheme()       { return current; }

    public static Color getBgColor()     { return switch(current){ case NEON->Constants.NEON_BG;     case CLASSIC->Constants.CLASSIC_BG;     default->Constants.DARK_BG; }; }
    public static Color getBoardColor()  { return switch(current){ case NEON->Constants.NEON_BOARD;  case CLASSIC->Constants.CLASSIC_BOARD;  default->Constants.DARK_BOARD; }; }
    public static Color getCellColor()   { return switch(current){ case NEON->Constants.NEON_CELL;   case CLASSIC->Constants.CLASSIC_CELL;   default->Constants.DARK_CELL; }; }
    public static Color getPlayer1Color(){ return switch(current){ case NEON->Constants.NEON_P1;     case CLASSIC->Constants.CLASSIC_P1;     default->Constants.DARK_P1; }; }
    public static Color getPlayer2Color(){ return switch(current){ case NEON->Constants.NEON_P2;     case CLASSIC->Constants.CLASSIC_P2;     default->Constants.DARK_P2; }; }
    public static Color getAccentColor() { return switch(current){ case NEON->Constants.NEON_ACCENT; case CLASSIC->Constants.CLASSIC_ACCENT; default->Constants.DARK_ACCENT; }; }
    public static Color getTextColor()   { return switch(current){ case NEON->Constants.NEON_TEXT;   case CLASSIC->Constants.CLASSIC_TEXT;   default->Constants.DARK_TEXT; }; }

    public static Color getPlayerColor(int id) {
        if (id == Constants.PLAYER_ONE) return getPlayer1Color();
        if (id == Constants.PLAYER_TWO) return getPlayer2Color();
        return getCellColor();
    }
}
