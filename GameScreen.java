package gui;

import controller.GameController;
import controller.GameController.*;
import controller.SoundManager;
import model.Player;
import utils.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameScreen extends JPanel {

    private GameFrame frame;
    private GameController controller;
    private GamePanel gamePanel;
    private JPanel topBar;
    private RoundedButton menuBtn, restartBtn, undoBtn, newGameBtn;
    private JLabel seriesLabel;

    public GameScreen(GameFrame frame, GameController ctrl) {
        this.frame = frame; this.controller = ctrl;
        setLayout(new BorderLayout()); setOpaque(false);
        buildTopBar();
        gamePanel = new GamePanel(frame, ctrl);
        add(gamePanel, BorderLayout.CENTER);
        setupKeys(); registerListener();
    }

    private void buildTopBar() {
        topBar = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0,0,new Color(0,0,0,160),0,getHeight(),new Color(0,0,0,50));
                g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight());
                // Bottom separator line
                g2.setColor(new Color(255,255,255,20));
                g2.drawLine(0,getHeight()-1,getWidth(),getHeight()-1);
                g2.dispose();
            }
        };
        topBar.setOpaque(false);
        topBar.setPreferredSize(new Dimension(1000, 52));

        menuBtn = makeBtn("← Menu", new Color(50,55,82), 10, 8, 108, 36);
        menuBtn.addActionListener(e -> { SoundManager.getInstance().playClick(); gamePanel.stopTimers(); frame.showMenu(); });
        topBar.add(menuBtn);

        restartBtn = makeBtn("↺ Restart", new Color(50,55,82), 126, 8, 118, 36);
        restartBtn.addActionListener(e -> { SoundManager.getInstance().playClick(); gamePanel.stopTimers(); showNewGame(false); controller.resetGame(); });
        topBar.add(restartBtn);

        undoBtn = makeBtn("↩ Undo", new Color(72,60,115), 252, 8, 102, 36);
        undoBtn.addActionListener(e -> { SoundManager.getInstance().playUndo(); controller.undoMove(); showNewGame(false); });
        topBar.add(undoBtn);

        seriesLabel = new JLabel("", SwingConstants.CENTER);
        seriesLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        seriesLabel.setForeground(new Color(130,145,185));
        topBar.add(seriesLabel);

        newGameBtn = makeBtn("▶ Next Round", ThemeManager.getAccentColor(), 0, 8, 138, 36);
        newGameBtn.setVisible(false);
        newGameBtn.addActionListener(e -> {
            SoundManager.getInstance().playClick(); gamePanel.stopTimers(); showNewGame(false);
            if (controller.getGameState() == GameState.SERIES_END) controller.resetGame();
            else controller.nextRound();
        });
        topBar.add(newGameBtn);

        add(topBar, BorderLayout.NORTH);
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { relayoutTopBar(); }
        });
    }

    private RoundedButton makeBtn(String text, Color color, int x, int y, int w, int h) {
        RoundedButton b = new RoundedButton(text);
        b.setBaseColor(color); b.setBounds(x, y, w, h);
        return b;
    }

    private void relayoutTopBar() {
        int w = getWidth();
        if (w == 0) return;
        newGameBtn.setBounds(w - 148, 8, 138, 36);
        seriesLabel.setBounds(360, 10, w - 520, 30);
        topBar.repaint();
    }

    private void registerListener() {
        controller.addListener(new GameListener() {
            @Override public void onGameStateChanged(GameState st) {
                boolean ended = st==GameState.WIN||st==GameState.DRAW||st==GameState.SERIES_END;
                showNewGame(ended); updateUndo(); updateSeriesLabel();
                if (st==GameState.SERIES_END) newGameBtn.setText("▶ New Series");
                else if (ended) newGameBtn.setText("▶ Next Round");
            }
            @Override public void onTurnChanged(Player p) { updateUndo(); }
            @Override public void onDiscDropped(int c,int r,int pid){}
            @Override public void onTimerTick(int s){}
            @Override public void onUndoPerformed(){ showNewGame(false); updateUndo(); }
            @Override public void onAiThinking(boolean t){ undoBtn.setEnabled(!t); undoBtn.setBaseColor(t?new Color(42,40,65):new Color(72,60,115)); }
        });
    }

    private void updateUndo() {
        boolean can = controller.getBoard().canUndo()
                && controller.getGameState()!=GameState.SERIES_END
                && controller.getGameState()!=GameState.ANIMATING;
        undoBtn.setEnabled(can);
        undoBtn.setBaseColor(can?new Color(72,60,115):new Color(42,40,65));
    }

    private void updateSeriesLabel() {
        int sm = GameSettings.getInstance().getSeriesMode();
        if (sm==Constants.SERIES_NONE){ seriesLabel.setText(""); return; }
        seriesLabel.setText(GameSettings.getInstance().getSeriesName()+" — "
            +controller.getPlayer1().getName()+" "+controller.getSeriesWinsP1()
            +" : "+controller.getSeriesWinsP2()+" "+controller.getPlayer2().getName());
    }

    private void showNewGame(boolean show) { newGameBtn.setVisible(show); topBar.repaint(); }

    private void setupKeys() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                switch(e.getKeyCode()) {
                    case KeyEvent.VK_R -> { SoundManager.getInstance().playClick(); gamePanel.stopTimers(); showNewGame(false); controller.resetGame(); }
                    case KeyEvent.VK_U -> { SoundManager.getInstance().playUndo(); controller.undoMove(); showNewGame(false); }
                    case KeyEvent.VK_N -> {
                        GameState st=controller.getGameState();
                        if(st==GameState.WIN||st==GameState.DRAW){ gamePanel.stopTimers(); showNewGame(false); controller.nextRound(); }
                        else if(st==GameState.SERIES_END){ gamePanel.stopTimers(); showNewGame(false); controller.resetGame(); }
                    }
                    case KeyEvent.VK_M,KeyEvent.VK_ESCAPE -> { SoundManager.getInstance().playClick(); gamePanel.stopTimers(); frame.showMenu(); }
                }
            }
        });
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint bg=new GradientPaint(0,0,ThemeManager.getBgColor(),getWidth(),getHeight(),ThemeManager.getBoardColor().darker());
        g2.setPaint(bg); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
    }

    public void requestFocusOnPanel(){ SwingUtilities.invokeLater(this::requestFocusInWindow); }
    public GamePanel getGamePanel()  { return gamePanel; }
}
