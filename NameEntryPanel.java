package gui;

import controller.GameController.GameMode;
import controller.SoundManager;
import utils.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Pre-game screen where players enter their names and pick the series mode.
 */
public class NameEntryPanel extends JPanel {

    private GameFrame frame;
    private GameMode  mode;

    private JTextField p1Field, p2Field;
    private JComboBox<String> seriesBox;

    public NameEntryPanel(GameFrame frame, GameMode mode) {
        this.frame = frame;
        this.mode  = mode;
        setOpaque(false);
        setLayout(null);
        buildUI();
    }

    private void buildUI() {
        int w = Constants.WINDOW_WIDTH;
        boolean isAI = (mode == GameMode.PVA);

        // Title
        JLabel title = new JLabel(isAI ? "Player vs AI" : "Player vs Player", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(ThemeManager.getTextColor());
        title.setBounds(0, 30, w, 50);
        add(title);

        JLabel sub = new JLabel("Enter player details before the game starts", SwingConstants.CENTER);
        sub.setFont(Constants.FONT_SUBTITLE);
        sub.setForeground(new Color(120, 130, 165));
        sub.setBounds(0, 78, w, 28);
        add(sub);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(50, 58, 90));
        sep.setBounds(80, 114, w - 160, 2);
        add(sep);

        // Player 1 card
        int cardW = 340, cardH = 160;
        int cardY = 140;
        int p1X = isAI ? (w - cardW) / 2 : w / 2 - cardW - 20;
        int p2X = w / 2 + 20;

        addPlayerCard(p1X, cardY, cardW, cardH, "Player 1",
                ThemeManager.getPlayer1Color(), false);
        p1Field = addNameField(p1X + 20, cardY + 80, cardW - 40,
                GameSettings.getInstance().getPlayer1Name());

        if (!isAI) {
            addPlayerCard(p2X, cardY, cardW, cardH, "Player 2",
                    ThemeManager.getPlayer2Color(), false);
            p2Field = addNameField(p2X + 20, cardY + 80, cardW - 40,
                    GameSettings.getInstance().getPlayer2Name());
        } else {
            // AI card (read-only)
            addPlayerCard(p2X, cardY, cardW, cardH, "AI Opponent",
                    ThemeManager.getPlayer2Color(), true);
            JLabel aiDiff = new JLabel("Difficulty: " + GameSettings.getInstance().getDifficultyName(),
                    SwingConstants.CENTER);
            aiDiff.setFont(Constants.FONT_LABEL);
            aiDiff.setForeground(ThemeManager.getPlayer2Color());
            aiDiff.setBounds(p2X, cardY + 90, cardW, 28);
            add(aiDiff);
        }

        // Series mode
        JLabel seriesLbl = new JLabel("Game Mode:", SwingConstants.CENTER);
        seriesLbl.setFont(Constants.FONT_LABEL);
        seriesLbl.setForeground(ThemeManager.getAccentColor());
        seriesLbl.setBounds(0, 340, w, 28);
        add(seriesLbl);

        String[] seriesOpts = {"Single Game", "Best of 3", "Best of 5"};
        seriesBox = new JComboBox<>(seriesOpts);
        seriesBox.setBackground(new Color(28, 33, 56));
        seriesBox.setForeground(ThemeManager.getTextColor());
        seriesBox.setFont(Constants.FONT_LABEL);
        int sMode = GameSettings.getInstance().getSeriesMode();
        seriesBox.setSelectedIndex(sMode == Constants.SERIES_BO3 ? 1
                : sMode == Constants.SERIES_BO5 ? 2 : 0);
        seriesBox.setBounds((w - 220) / 2, 372, 220, 38);
        add(seriesBox);

        // Keyboard tip
        JLabel tipLbl = new JLabel("Tip: R=Restart  U=Undo  N=Next Round  M=Menu",
                SwingConstants.CENTER);
        tipLbl.setFont(Constants.FONT_SMALL);
        tipLbl.setForeground(new Color(80, 92, 128));
        tipLbl.setBounds(0, 430, w, 22);
        add(tipLbl);

        // Buttons
        int btnY = 480, btnW2 = 220, btnH = 50;

        RoundedButton startBtn = new RoundedButton("▶  Start Game");
        startBtn.setBounds((w / 2) - btnW2 - 14, btnY, btnW2, btnH);
        startBtn.addActionListener(e -> {
            SoundManager.getInstance().playClick();
            applyAndStart();
        });
        add(startBtn);

        RoundedButton backBtn = new RoundedButton("← Back");
        backBtn.setBaseColor(new Color(55, 62, 95));
        backBtn.setBounds((w / 2) + 14, btnY, btnW2, btnH);
        backBtn.addActionListener(e -> {
            SoundManager.getInstance().playClick();
            frame.showMenu();
        });
        add(backBtn);

        // Enter key on name fields starts game
        KeyAdapter enterStart = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) applyAndStart();
            }
        };
        if (p1Field != null) p1Field.addKeyListener(enterStart);
        if (p2Field != null) p2Field.addKeyListener(enterStart);
    }

    private void addPlayerCard(int x, int y, int w, int h, String label, Color accent, boolean isAI) {
        JPanel card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 24, 42));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 120));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBounds(x, y, w, h);

        // Disc indicator
        JPanel disc = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight()) - 4;
                GradientPaint gp = new GradientPaint(0, 0, accent.brighter(), s, s, accent.darker());
                g2.setPaint(gp);
                g2.fillOval(2, 2, s, s);
                g2.setColor(new Color(255,255,255,70));
                g2.fillOval(s/5+2, s/8+2, s*3/5, s*2/5);
                g2.dispose();
            }
        };
        disc.setOpaque(false);
        disc.setBounds(w/2 - 22, 12, 44, 44);
        card.add(disc);

        JLabel lbl = new JLabel(label + (isAI ? " 🤖" : ""), SwingConstants.CENTER);
        lbl.setFont(Constants.FONT_LABEL);
        lbl.setForeground(ThemeManager.getTextColor());
        lbl.setBounds(0, 58, w, 22);
        card.add(lbl);

        add(card);
    }

    private JTextField addNameField(int x, int y, int w, String placeholder) {
        JTextField tf = new JTextField(placeholder) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(12, 14, 26));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                Color border = isFocusOwner() ? ThemeManager.getAccentColor() : new Color(50, 58, 90);
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setForeground(ThemeManager.getTextColor());
        tf.setCaretColor(ThemeManager.getAccentColor());
        tf.setFont(Constants.FONT_LABEL);
        tf.setHorizontalAlignment(JTextField.CENTER);
        tf.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        tf.setBounds(x, y, w, 38);
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { tf.selectAll(); tf.repaint(); }
            @Override public void focusLost(FocusEvent e)   { tf.repaint(); }
        });
        add(tf);
        return tf;
    }

    private void applyAndStart() {
        // Save names
        if (p1Field != null) GameSettings.getInstance().setPlayer1Name(p1Field.getText());
        if (p2Field != null) GameSettings.getInstance().setPlayer2Name(p2Field.getText());

        // Save series mode
        int[] seriesVals = {Constants.SERIES_NONE, Constants.SERIES_BO3, Constants.SERIES_BO5};
        GameSettings.getInstance().setSeriesMode(seriesVals[seriesBox.getSelectedIndex()]);

        frame.startGame(mode);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        GradientPaint bg = new GradientPaint(0, 0, ThemeManager.getBgColor(),
                getWidth(), getHeight(), ThemeManager.getBoardColor().darker());
        g2.setPaint(bg);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
