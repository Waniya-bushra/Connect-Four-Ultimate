package gui;

import controller.GameController;
import utils.Constants;
import utils.ThemeColors;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Scoreboard panel showing session win/loss/draw tallies.
 */
public class ScorePanel extends JPanel {

    private final GameFrame      frame;
    private final GameController ctrl;

    public ScorePanel(GameFrame frame, GameController ctrl) {
        this.frame = frame;
        this.ctrl  = ctrl;
        setLayout(null);
        setOpaque(true);
    }

    @Override public void addNotify() {
        super.addNotify();
        refresh();
    }

    private void refresh() {
        removeAll();
        ThemeColors tc = Constants.getTheme(ctrl.getTheme());

        JLabel title = new JLabel("Scoreboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(tc.textPrimary);
        title.setBounds(0, 30, Constants.WINDOW_WIDTH, 55);
        add(title);

        // Score cards
        addScoreCard(ctrl.getPlayer1().getName(),
                     ctrl.getP1Wins(), tc.player1, tc, 120, 130);
        addScoreCard("Draws",
                     ctrl.getDraws(), tc.textSecondary, tc, 375, 130);
        addScoreCard(ctrl.getPlayer2().getName(),
                     ctrl.getP2Wins(), tc.player2, tc, 620, 130);

        // Win-rate bar
        drawWinRateSection(tc);

        // Buttons
        JButton reset = styledButton("Reset Scores", tc);
        reset.setBounds(200, 480, 180, 48);
        reset.addActionListener(e -> { ctrl.resetAll(); refresh(); });
        add(reset);

        JButton back = styledButton("◀  Back", tc);
        back.setBounds(520, 480, 180, 48);
        back.addActionListener(e -> frame.showCard(GameFrame.CARD_MENU));
        add(back);

        revalidate();
        repaint();
    }

    private void addScoreCard(String name, int value, Color accent,
                               ThemeColors tc, int x, int y) {
        JPanel card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(tc.board);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 20, 20);
                g2.setStroke(new BasicStroke(1f));
                // Coloured top bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth(), 8, 8, 8);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBounds(x, y, 160, 200);

        JLabel num = new JLabel(String.valueOf(value), SwingConstants.CENTER);
        num.setFont(new Font("Segoe UI", Font.BOLD, 64));
        num.setForeground(accent);
        num.setBounds(0, 20, 160, 90);
        card.add(num);

        JLabel lbl = new JLabel(name, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lbl.setForeground(tc.textSecondary);
        lbl.setBounds(0, 120, 160, 30);
        card.add(lbl);

        add(card);
    }

    private void drawWinRateSection(ThemeColors tc) {
        // Informational label area
        JLabel info = new JLabel("Session Statistics", SwingConstants.CENTER);
        info.setFont(new Font("Segoe UI", Font.BOLD, 18));
        info.setForeground(tc.textSecondary);
        info.setBounds(0, 360, Constants.WINDOW_WIDTH, 30);
        add(info);

        int total = ctrl.getP1Wins() + ctrl.getP2Wins() + ctrl.getDraws();
        String stat = total == 0 ? "No games played yet."
            : String.format("Total games: %d  |  %s win rate: %.0f%%  |  %s win rate: %.0f%%",
              total,
              ctrl.getPlayer1().getName(),
              total > 0 ? 100.0 * ctrl.getP1Wins() / total : 0.0,
              ctrl.getPlayer2().getName(),
              total > 0 ? 100.0 * ctrl.getP2Wins() / total : 0.0);

        JLabel statLbl = new JLabel(stat, SwingConstants.CENTER);
        statLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statLbl.setForeground(tc.textSecondary);
        statLbl.setBounds(0, 395, Constants.WINDOW_WIDTH, 25);
        add(statLbl);
    }

    private JButton styledButton(String text, ThemeColors tc) {
        JButton btn = new JButton(text) {
            private boolean hov = false;
            { addMouseListener(new MouseAdapter(){
                  public void mouseEntered(MouseEvent e){hov=true;repaint();}
                  public void mouseExited (MouseEvent e){hov=false;repaint();}
              });
              setOpaque(false); setContentAreaFilled(false);
              setBorderPainted(false); setFocusPainted(false);
              setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hov ? tc.accent : tc.board);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(tc.textPrimary);
                g2.setFont(new Font("Segoe UI",Font.BOLD,15));
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                              (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setForeground(tc.textPrimary);
        return btn;
    }

    @Override protected void paintComponent(Graphics g) {
        ThemeColors tc = Constants.getTheme(ctrl.getTheme());
        g.setColor(tc.background);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
