package utils;

import java.awt.Color;

/**
 * Immutable value-object holding all colours for a visual theme.
 */
public final class ThemeColors {

    public final Color background;
    public final Color board;
    public final Color boardBorder;
    public final Color emptyCell;
    public final Color player1;
    public final Color player2;
    public final Color textPrimary;
    public final Color textSecondary;
    public final Color accent;
    public final Color success;

    public ThemeColors(Color background, Color board, Color boardBorder,
                       Color emptyCell, Color player1, Color player2,
                       Color textPrimary, Color textSecondary,
                       Color accent, Color success) {
        this.background    = background;
        this.board         = board;
        this.boardBorder   = boardBorder;
        this.emptyCell     = emptyCell;
        this.player1       = player1;
        this.player2       = player2;
        this.textPrimary   = textPrimary;
        this.textSecondary = textSecondary;
        this.accent        = accent;
        this.success       = success;
    }

    /** Returns the disc colour for a given player id (1 or 2). */
    public Color getPlayerColor(int playerId) {
        return playerId == 1 ? player1 : player2;
    }
}
