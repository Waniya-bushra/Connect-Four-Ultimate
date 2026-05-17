package gui;

import controller.GameController;
import controller.GameController.*;
import controller.SoundManager;
import model.*;
import utils.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.Timer;
import java.util.*;

public class GamePanel extends JPanel implements GameController.GameListener {

    private GameFrame frame;
    private GameController controller;

    // Board geometry — computed dynamically
    private int boardX, boardY, boardW, boardH;
    private int cellSize;
    private int discPad;

    // Hover
    private int hoverCol = -1;

    // Drop animation
    private boolean animating = false;
    private int animCol, animRow, animPid;
    private float animY, animTargetY, animVel = 0f;
    private int bounceCount = 0;
    private Timer animTimer;

    // Win line
    private float winLineProg = 0f;
    private Timer winLineTimer;

    // Win flash + particles
    private float winFlash = 0f;
    private Timer winTimer;
    private java.util.List<WinParticle> winParticles = new ArrayList<>();
    private java.util.List<ConfettiPiece> confetti   = new ArrayList<>();

    // Background animation
    private float bgTime = 0f;
    private Timer bgTimer;

    // AI dots
    private int aiDotFrame = 0;
    private boolean aiThinking = false;
    private Timer aiDotTimer;

    // Timer display
    private int timerDisplay = -1;
    private float timerPulse = 0f;

    // End screen fade-in
    private float endAlpha = 0f;
    private Timer endFadeTimer;

    private Random rand = new Random();

    public GamePanel(GameFrame frame, GameController ctrl) {
        this.frame = frame;
        this.controller = ctrl;
        setOpaque(false);
        ctrl.addListener(this);
        setupMouse();
        startBgTimer();
        startAiDotTimer();
    }

    // ── Layout ────────────────────────────────────────────────────────────────

    private void recalcBoard() {
        int w = getWidth(), h = getHeight();
        // Reserve top for status bar, bottom for col numbers + end text
        int topReserve    = (int)(h * 0.18);
        int bottomReserve = (int)(h * 0.14);
        int availH = h - topReserve - bottomReserve;
        int availW = (int)(w * 0.80);

        // Fit board inside available space
        int byCell = availH / Constants.ROWS;
        int bxCell = availW / Constants.COLS;
        cellSize   = Math.min(byCell, bxCell);
        cellSize   = Math.max(60, Math.min(cellSize, 110));
        discPad    = Math.max(6, cellSize / 11);

        boardW = cellSize * Constants.COLS;
        boardH = cellSize * Constants.ROWS;
        boardX = (w - boardW) / 2;
        boardY = topReserve + (availH - boardH) / 2;
    }

    private int cx(int col) { return boardX + col * cellSize; }
    private int cy(int row) { return boardY + row * cellSize; }

    // ── Mouse ─────────────────────────────────────────────────────────────────

    private void setupMouse() {
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                if (controller.getGameState() != GameState.PLAYING) return;
                if (!controller.getCurrentPlayer().isHuman()) return;
                int col = colFromX(e.getX());
                if (col != hoverCol) { hoverCol = col; repaint(); }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (controller.getGameState() != GameState.PLAYING) return;
                if (!controller.getCurrentPlayer().isHuman()) return;
                int col = colFromX(e.getX());
                if (col >= 0) controller.makeMove(col);
            }
            @Override public void mouseExited(MouseEvent e) { hoverCol = -1; repaint(); }
        });
    }

    private int colFromX(int mx) {
        if (mx < boardX || mx > boardX + boardW) return -1;
        int c = (mx - boardX) / cellSize;
        return (c >= 0 && c < Constants.COLS) ? c : -1;
    }

    // ── Timers ────────────────────────────────────────────────────────────────

    private void startBgTimer() {
        bgTimer = new Timer(20, e -> { bgTime += 0.018f; repaint(); });
        bgTimer.start();
    }

    private void startAiDotTimer() {
        aiDotTimer = new Timer(420, e -> { aiDotFrame = (aiDotFrame + 1) % 4; repaint(); });
        aiDotTimer.start();
    }

    public void stopTimers() {
        for (Timer t : new Timer[]{animTimer, winTimer, winLineTimer, bgTimer, aiDotTimer, endFadeTimer})
            if (t != null && t.isRunning()) t.stop();
    }

    // ── Paint ─────────────────────────────────────────────────────────────────

    @Override protected void paintComponent(Graphics g) {
        recalcBoard();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,     RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth(), h = getHeight();

        drawBackground(g2, w, h);
        drawStatusBar(g2, w, h);
        drawSeriesBar(g2, w);
        drawColumnNumbers(g2);
        drawHoverIndicator(g2);
        drawBoard(g2);
        drawDiscs(g2);
        drawWinLine(g2);
        if (animating) drawAnimDisc(g2);
        drawWinParticles(g2);
        drawConfetti(g2);
        drawAiOverlay(g2, w);
        drawMoveCounter(g2, w, h);

        GameState st = controller.getGameState();
        if (st == GameState.WIN || st == GameState.DRAW || st == GameState.SERIES_END)
            drawEndOverlay(g2, w, h);

        g2.dispose();
    }

    // ── Background ────────────────────────────────────────────────────────────

    private void drawBackground(Graphics2D g2, int w, int h) {
        // Animated gradient background
        Color c1 = ThemeManager.getBgColor();
        Color c2 = ThemeManager.getBoardColor().darker();
        GradientPaint bg = new GradientPaint(0, 0, c1, w, h, c2);
        g2.setPaint(bg); g2.fillRect(0, 0, w, h);

        // Pulsing radial glow behind board
        Color ac = ThemeManager.getAccentColor();
        float pulse = (float)(0.5 + 0.5 * Math.sin(bgTime * 1.2));
        int gR = boardW / 2 + 60;
        for (int i = 8; i >= 1; i--) {
            int a = (int)(pulse * 18 * (9 - i) / 8f);
            g2.setColor(new Color(ac.getRed(), ac.getGreen(), ac.getBlue(), a));
            g2.fillOval(boardX + boardW/2 - gR - i*8, boardY + boardH/2 - gR - i*8,
                    (gR + i*8)*2, (gR + i*8)*2);
        }

        // Subtle grid lines
        g2.setColor(new Color(255, 255, 255, 9));
        g2.setStroke(new BasicStroke(1f));
        for (int x = 0; x < w; x += 60) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 60) g2.drawLine(0, y, w, y);
        g2.setStroke(new BasicStroke(1f));
    }

    // ── Status Bar ────────────────────────────────────────────────────────────

    private void drawStatusBar(Graphics2D g2, int w, int h) {
        Player p1   = controller.getPlayer1();
        Player p2   = controller.getPlayer2();
        Player curr = controller.getCurrentPlayer();
        GameState st = controller.getGameState();

        boolean p1Active = curr == p1 && st == GameState.PLAYING;
        boolean p2Active = curr == p2 && st == GameState.PLAYING;

        // Card dimensions — scale with window
        int cardW = clamp(w / 5, 160, 230);
        int cardH = clamp(h / 10, 64, 88);
        int cardY = clamp(h / 40, 8, 16);

        drawPlayerCard(g2, p1, 16, cardY, cardW, cardH, p1Active, 1);
        drawPlayerCard(g2, p2, w - cardW - 16, cardY, cardW, cardH, p2Active, 2);

        // Center status text
        String status;
        Color  statusColor;
        if (st == GameState.WIN || st == GameState.SERIES_END) {
            status = controller.getWinner().getName() + " WINS!";
            statusColor = controller.getWinner().getColor();
        } else if (st == GameState.DRAW) {
            status = "IT'S A DRAW!";
            statusColor = ThemeManager.getAccentColor();
        } else {
            status = curr.getName() + "'s Turn";
            statusColor = curr.getColor();
        }

        int fontSize = clamp(w / 42, 16, 24);
        g2.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(status)) / 2;
        int ty = cardY + cardH / 2 + fm.getAscent() / 2;

        // Text glow
        for (int i = 4; i >= 1; i--) {
            g2.setColor(new Color(statusColor.getRed(), statusColor.getGreen(), statusColor.getBlue(), 30));
            g2.drawString(status, tx - i, ty); g2.drawString(status, tx + i, ty);
        }
        g2.setColor(new Color(0, 0, 0, 120)); g2.drawString(status, tx + 2, ty + 2);
        g2.setColor(statusColor); g2.drawString(status, tx, ty);

        // Timer
        if (GameSettings.getInstance().isTimerEnabled() && timerDisplay >= 0 && st == GameState.PLAYING) {
            timerPulse += 0.15f;
            Color tc = timerDisplay <= 5
                    ? new Color(255, 60 + (int)(50 * Math.abs(Math.sin(timerPulse))), 60)
                    : ThemeManager.getTextColor();
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(tc);
            String ts = "⏱ " + timerDisplay + "s";
            if (timerDisplay <= 5) SoundManager.getInstance().playTimerBeep();
            g2.drawString(ts, (w - g2.getFontMetrics().stringWidth(ts)) / 2, ty + fontSize + 4);
        }
    }

    private void drawPlayerCard(Graphics2D g2, Player p, int x, int y, int cw, int ch, boolean active, int side) {
        // Card shadow
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillRoundRect(x + 3, y + 4, cw, ch, 16, 16);

        // Card background
        Color bgCard = active
                ? new Color(ThemeManager.getAccentColor().getRed(),
                            ThemeManager.getAccentColor().getGreen(),
                            ThemeManager.getAccentColor().getBlue(), 40)
                : new Color(0, 0, 0, 60);
        g2.setColor(bgCard);
        g2.fillRoundRect(x, y, cw, ch, 16, 16);

        // Active border glow
        if (active) {
            Color ac = ThemeManager.getAccentColor();
            for (int i = 3; i >= 1; i--) {
                g2.setColor(new Color(ac.getRed(), ac.getGreen(), ac.getBlue(), 25 * i));
                g2.setStroke(new BasicStroke(i * 1.5f));
                g2.drawRoundRect(x - i, y - i, cw + i*2, ch + i*2, 16+i, 16+i);
            }
            g2.setColor(ac); g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x, y, cw, ch, 16, 16);
            g2.setStroke(new BasicStroke(1f));
        } else {
            g2.setColor(new Color(255, 255, 255, 15)); g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, cw, ch, 16, 16);
        }

        // Disc icon
        int ds = clamp(ch / 2, 24, 36);
        int dx = x + 12, dy = y + (ch - ds) / 2;
        drawDisc(g2, dx, dy, ds, p.getId(), false);

        // Name
        int nameSize = clamp(ch / 5, 11, 15);
        g2.setFont(new Font("Segoe UI", Font.BOLD, nameSize));
        g2.setColor(active ? ThemeManager.getTextColor() : new Color(140, 150, 175));
        String nameStr = p.getName().length() > 12 ? p.getName().substring(0, 11) + "…" : p.getName();
        g2.drawString(nameStr, dx + ds + 9, y + ch / 2 - 2);

        // Stats
        g2.setFont(new Font("Segoe UI", Font.PLAIN, clamp(ch / 6, 10, 13)));
        g2.setColor(new Color(130, 140, 170));
        g2.drawString("W:" + p.getWins() + "  L:" + p.getLosses() + "  D:" + p.getDraws(),
                dx + ds + 9, y + ch / 2 + nameSize + 2);

        // Streak
        if (p.getWinStreak() > 1) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, clamp(ch / 6, 10, 12)));
            g2.setColor(new Color(255, 190, 0));
            g2.drawString("🔥 " + p.getWinStreak(), dx + ds + 9, y + ch - 10);
        }
    }

    // ── Series Bar ────────────────────────────────────────────────────────────

    private void drawSeriesBar(Graphics2D g2, int w) {
        int sm = GameSettings.getInstance().getSeriesMode();
        if (sm == Constants.SERIES_NONE) return;
        int needed = sm / 2 + 1;
        int p1w = controller.getSeriesWinsP1(), p2w = controller.getSeriesWinsP2();
        int ps = 14, pg = 5;
        int totalW = (needed * (ps + pg) - pg) * 2 + 50;
        int sx = (w - totalW) / 2;
        int sy = boardY - clamp(boardH / 12, 24, 36);

        for (int i = 0; i < needed; i++) {
            Color c = i < p1w ? ThemeManager.getPlayer1Color() : new Color(40, 45, 70);
            if (i < p1w) { g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),60)); g2.fillOval(sx+i*(ps+pg)-3,sy-3,ps+6,ps+6); }
            g2.setColor(c); g2.fillOval(sx + i*(ps+pg), sy, ps, ps);
            g2.setColor(c.brighter()); g2.setStroke(new BasicStroke(1f)); g2.drawOval(sx+i*(ps+pg),sy,ps,ps);
        }

        g2.setFont(new Font("Segoe UI", Font.BOLD, 12)); g2.setColor(new Color(140, 155, 195));
        String lbl = GameSettings.getInstance().getSeriesName();
        int lx = sx + needed*(ps+pg) + 5;
        g2.drawString(lbl, lx, sy + ps - 1);

        int p2Start = lx + g2.getFontMetrics().stringWidth(lbl) + 5;
        for (int i = 0; i < needed; i++) {
            Color c = i < p2w ? ThemeManager.getPlayer2Color() : new Color(40, 45, 70);
            if (i < p2w) { g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),60)); g2.fillOval(p2Start+i*(ps+pg)-3,sy-3,ps+6,ps+6); }
            g2.setColor(c); g2.fillOval(p2Start+i*(ps+pg),sy,ps,ps);
            g2.setColor(c.brighter()); g2.drawOval(p2Start+i*(ps+pg),sy,ps,ps);
        }
        g2.setStroke(new BasicStroke(1f));
    }

    // ── Column Numbers ────────────────────────────────────────────────────────

    private void drawColumnNumbers(Graphics2D g2) {
        if (!GameSettings.getInstance().isShowColNums()) return;
        int fontSize = clamp(cellSize / 7, 11, 15);
        g2.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        for (int c = 0; c < Constants.COLS; c++) {
            boolean isH = c == hoverCol;
            Color col = isH ? ThemeManager.getPlayerColor(controller.getCurrentPlayer().getId())
                            : new Color(70, 80, 115);
            if (isH) {
                g2.setColor(new Color(col.getRed(),col.getGreen(),col.getBlue(),60));
                g2.setFont(new Font("Segoe UI", Font.BOLD, fontSize + 1));
            }
            g2.setColor(col);
            String n = String.valueOf(c + 1);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(n, cx(c) + cellSize/2 - fm.stringWidth(n)/2, boardY + boardH + clamp(cellSize/6, 16, 24));
        }
    }

    // ── Hover Indicator ───────────────────────────────────────────────────────

    private void drawHoverIndicator(Graphics2D g2) {
        if (hoverCol < 0 || controller.getGameState() != GameState.PLAYING) return;
        if (!controller.getCurrentPlayer().isHuman()) return;
        if (controller.getBoard().isColumnFull(hoverCol)) return;

        Color hc = ThemeManager.getPlayerColor(controller.getCurrentPlayer().getId());

        // Column highlight
        g2.setColor(new Color(hc.getRed(), hc.getGreen(), hc.getBlue(), 45));
        g2.fillRoundRect(cx(hoverCol) + 2, boardY, cellSize - 4, boardH, 8, 8);

        // Animated bouncing arrow
        float bounce = (float)(Math.sin(bgTime * 4.0) * 5);
        int ax = cx(hoverCol) + cellSize / 2;
        int arrowBase = boardY - (int)(cellSize * 0.18) + (int)bounce;
        int arrowH = clamp(cellSize / 5, 12, 20);
        int arrowW = clamp(cellSize / 4, 12, 22);

        // Arrow glow
        for (int i = 4; i >= 1; i--) {
            g2.setColor(new Color(hc.getRed(), hc.getGreen(), hc.getBlue(), 15 * i));
            int[] arX = {ax - arrowW - i, ax + arrowW + i, ax};
            int[] arY = {arrowBase - i, arrowBase - i, arrowBase + arrowH + i};
            g2.fillPolygon(arX, arY, 3);
        }

        int[] arX = {ax - arrowW, ax + arrowW, ax};
        int[] arY = {arrowBase, arrowBase, arrowBase + arrowH};
        g2.setColor(hc); g2.fillPolygon(arX, arY, 3);
        g2.setColor(hc.brighter()); g2.setStroke(new BasicStroke(1.5f));
        g2.drawPolygon(arX, arY, 3); g2.setStroke(new BasicStroke(1f));
    }

    // ── Board ─────────────────────────────────────────────────────────────────

    private void drawBoard(Graphics2D g2) {
        // Outer shadow
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillRoundRect(boardX + 8, boardY + 10, boardW, boardH, 22, 22);

        // Board body
        GradientPaint boardGrad = new GradientPaint(
                boardX, boardY, ThemeManager.getBoardColor().brighter(),
                boardX, boardY + boardH, ThemeManager.getBoardColor().darker());
        g2.setPaint(boardGrad);
        g2.fillRoundRect(boardX, boardY, boardW, boardH, 22, 22);

        // Board inner bevel
        g2.setColor(new Color(255, 255, 255, 12));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(boardX + 2, boardY + 2, boardW - 4, boardH - 4, 20, 20);

        // Outer glow border
        Color ac = ThemeManager.getAccentColor();
        float pulse = (float)(0.6 + 0.4 * Math.sin(bgTime * 1.5));
        for (int i = 4; i >= 1; i--) {
            int a = (int)(pulse * 22 * (5 - i) / 4f);
            g2.setColor(new Color(ac.getRed(), ac.getGreen(), ac.getBlue(), a));
            g2.setStroke(new BasicStroke(i * 1.5f));
            g2.drawRoundRect(boardX - i, boardY - i, boardW + i*2, boardH + i*2, 22+i, 22+i);
        }
        g2.setColor(ac); g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(boardX, boardY, boardW, boardH, 22, 22);
        g2.setStroke(new BasicStroke(1f));
    }

    // ── Discs ─────────────────────────────────────────────────────────────────

    private void drawDiscs(Graphics2D g2) {
        Board board = controller.getBoard();
        for (int r = 0; r < Constants.ROWS; r++) {
            for (int c = 0; c < Constants.COLS; c++) {
                int x = cx(c) + discPad, y = cy(r) + discPad;
                int ds = cellSize - discPad * 2;
                int occ = board.getCell(r, c).getOccupiedBy();
                if (occ == Constants.EMPTY) drawHole(g2, x, y, ds);
                else drawDisc(g2, x, y, ds, occ, board.getCell(r, c).isWinningCell());
            }
        }
    }

    private void drawHole(Graphics2D g2, int x, int y, int size) {
        // Deep hole shadow
        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillOval(x, y, size, size);
        // Inner dark circle
        g2.setColor(ThemeManager.getCellColor());
        g2.fillOval(x + 2, y + 2, size - 4, size - 4);
        // Inner ring
        g2.setColor(new Color(0, 0, 0, 80));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x + 4, y + 4, size - 8, size - 8);
        g2.setStroke(new BasicStroke(1f));
        // Subtle inner light
        g2.setColor(new Color(255, 255, 255, 8));
        g2.fillOval(x + size/4, y + size/6, size/3, size/4);
    }

    private void drawDisc(Graphics2D g2, int x, int y, int size, int pid, boolean isWin) {
        Color base = ThemeManager.getPlayerColor(pid);

        if (isWin) {
            float pulse = (float)(0.5 + 0.5 * Math.sin(winFlash * Math.PI * 2));
            // Outer rings
            for (int i = 12; i >= 1; i--) {
                int a = (int)(55 * pulse * (13 - i) / 12f);
                g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), a));
                g2.fillOval(x - i*2, y - i*2, size + i*4, size + i*4);
            }
            base = base.brighter();
        }

        // Shadow
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillOval(x + 2, y + 5, size, size);

        // Main gradient disc
        GradientPaint gp = new GradientPaint(x, y, base.brighter().brighter(), x + size, y + size, base.darker());
        g2.setPaint(gp); g2.fillOval(x, y, size, size);

        // Side rim
        g2.setColor(new Color(0, 0, 0, 50));
        g2.setStroke(new BasicStroke(2f)); g2.drawOval(x, y, size, size); g2.setStroke(new BasicStroke(1f));

        // Top shine (large)
        GradientPaint shine = new GradientPaint(
                x + size/4, y + size/8, new Color(255, 255, 255, 110),
                x + size/2, y + size/2, new Color(255, 255, 255, 0));
        g2.setPaint(shine);
        g2.fillOval(x + size/5, y + size/10, size * 3/5, size * 2/5);

        // Bottom subtle reflection
        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillOval(x + size/3, y + size*2/3, size/3, size/5);
    }

    // ── Win Line ──────────────────────────────────────────────────────────────

    private void drawWinLine(Graphics2D g2) {
        if (winLineProg <= 0) return;
        java.util.List<int[]> cells = controller.getBoard().getWinningCells();
        if (cells.size() < 4) return;

        int[] s = cells.get(0), e = cells.get(3);
        int half = cellSize / 2;
        int x1 = cx(s[1]) + half, y1 = cy(s[0]) + half;
        int x2 = cx(e[1]) + half, y2 = cy(e[0]) + half;
        float dx = (x2 - x1) * winLineProg, dy = (y2 - y1) * winLineProg;

        Color wc = ThemeManager.getPlayerColor(controller.getBoard().getCell(s[0], s[1]).getOccupiedBy());

        // Outer glow
        g2.setColor(new Color(wc.getRed(), wc.getGreen(), wc.getBlue(), 60));
        g2.setStroke(new BasicStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x1, y1, (int)(x1+dx), (int)(y1+dy));

        // Mid glow
        g2.setColor(new Color(wc.getRed(), wc.getGreen(), wc.getBlue(), 120));
        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x1, y1, (int)(x1+dx), (int)(y1+dy));

        // Core white line
        g2.setColor(new Color(255, 255, 255, 220));
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x1, y1, (int)(x1+dx), (int)(y1+dy));
        g2.setStroke(new BasicStroke(1f));
    }

    // ── Animating Disc ────────────────────────────────────────────────────────

    private void drawAnimDisc(Graphics2D g2) {
        int x = cx(animCol) + discPad;
        int ds = cellSize - discPad * 2;
        // Motion blur — draw faint discs above
        for (int i = 1; i <= 3; i++) {
            int blurA = 40 / i;
            Color bc = ThemeManager.getPlayerColor(animPid);
            g2.setColor(new Color(bc.getRed(), bc.getGreen(), bc.getBlue(), blurA));
            g2.fillOval(x, (int)animY - i * (int)(animVel * 0.3f), ds, ds);
        }
        drawDisc(g2, x, (int)animY, ds, animPid, false);
    }

    // ── Win Particles / Confetti ──────────────────────────────────────────────

    private void drawWinParticles(Graphics2D g2) {
        for (WinParticle p : winParticles) {
            int a = (int)(p.alpha * 255); if (a <= 0) continue;
            g2.setColor(new Color(p.c.getRed(), p.c.getGreen(), p.c.getBlue(), a));
            g2.fillOval((int)p.x - p.sz/2, (int)p.y - p.sz/2, p.sz, p.sz);
        }
    }

    private void drawConfetti(Graphics2D g2) {
        for (ConfettiPiece cp : confetti) {
            int a = Math.min(255, (int)(cp.alpha * 255)); if (a <= 0) continue;
            Graphics2D g3 = (Graphics2D) g2.create();
            g3.translate((int)cp.x, (int)cp.y); g3.rotate(cp.angle);
            g3.setColor(new Color(cp.c.getRed(), cp.c.getGreen(), cp.c.getBlue(), a));
            g3.fillRect(-cp.w/2, -cp.h/2, cp.w, cp.h);
            g3.dispose();
        }
    }

    // ── AI Thinking Overlay ───────────────────────────────────────────────────

    private void drawAiOverlay(Graphics2D g2, int w) {
        if (!aiThinking) return;
        StringBuilder sb = new StringBuilder("AI is thinking");
        for (int i = 0; i < aiDotFrame; i++) sb.append(".");
        String msg = sb.toString();

        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        FontMetrics fm = g2.getFontMetrics();
        int pw = fm.stringWidth(msg) + 28, ph = 34;
        int px = (w - pw) / 2, py = boardY - ph - 10;

        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(px, py, pw, ph, 12, 12);
        g2.setColor(ThemeManager.getAccentColor());
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(px, py, pw, ph, 12, 12);
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(ThemeManager.getPlayer2Color());
        g2.drawString(msg, px + 14, py + ph/2 + fm.getAscent()/2 - 1);
    }

    // ── Move Counter ──────────────────────────────────────────────────────────

    private void drawMoveCounter(Graphics2D g2, int w, int h) {
        if (!GameSettings.getInstance().isShowMoveCount()) return;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(new Color(80, 90, 120));
        String s = "Move #" + controller.getBoard().getMoveCount();
        g2.drawString(s, w - g2.getFontMetrics().stringWidth(s) - 12, h - 12);
    }

    // ── End Overlay ───────────────────────────────────────────────────────────

    private void drawEndOverlay(Graphics2D g2, int w, int h) {
        GameState st = controller.getGameState();
        String msg; Color msgColor;
        if (st == GameState.SERIES_END) {
            msg = controller.getSeriesWinner().getName() + " wins the series!";
            msgColor = controller.getSeriesWinner().getColor();
        } else if (st == GameState.WIN) {
            msg = controller.getWinner().getName() + " WINS!";
            msgColor = controller.getWinner().getColor();
        } else {
            msg = "IT'S A DRAW!";
            msgColor = ThemeManager.getAccentColor();
        }

        // Fade-in panel below board
        int panelY = boardY + boardH + 8;
        int panelH = h - panelY - 8;

        g2.setColor(new Color(0, 0, 0, (int)(100 * endAlpha)));
        g2.fillRoundRect(boardX, panelY, boardW, panelH, 16, 16);

        int fontSize = clamp(boardW / 14, 24, 46);
        g2.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(msg)) / 2;
        int ty = panelY + panelH / 2 + fm.getAscent() / 3;

        // Text glow
        for (int i = 5; i >= 1; i--) {
            g2.setColor(new Color(msgColor.getRed(), msgColor.getGreen(), msgColor.getBlue(), (int)(20 * endAlpha)));
            g2.drawString(msg, tx - i, ty); g2.drawString(msg, tx + i, ty);
        }
        g2.setColor(new Color(0, 0, 0, (int)(160 * endAlpha)));
        g2.drawString(msg, tx + 2, ty + 2);
        g2.setColor(new Color(msgColor.getRed(), msgColor.getGreen(), msgColor.getBlue(), (int)(255 * endAlpha)));
        g2.drawString(msg, tx, ty);

        // Hint
        g2.setFont(new Font("Segoe UI", Font.PLAIN, clamp(boardW / 35, 11, 14)));
        g2.setColor(new Color(160, 175, 210, (int)(200 * endAlpha)));
        String hint = st == GameState.SERIES_END
                ? "N = new series   M = menu"
                : "R = restart   U = undo   N = next round   M = menu";
        g2.drawString(hint, (w - g2.getFontMetrics().stringWidth(hint)) / 2, ty + fontSize + 4);
    }

    // ── Listener callbacks ────────────────────────────────────────────────────

    @Override public void onGameStateChanged(GameState st) {
        if (st == GameState.WIN || st == GameState.SERIES_END) startWinAnim();
        if (st == GameState.WIN || st == GameState.DRAW || st == GameState.SERIES_END) startEndFade();
        repaint();
    }
    @Override public void onTurnChanged(Player p)   { hoverCol = -1; repaint(); }
    @Override public void onDiscDropped(int col, int row, int pid) { startDropAnim(col, row, pid); }
    @Override public void onTimerTick(int s)         { timerDisplay = s; repaint(); }
    @Override public void onUndoPerformed() {
        winParticles.clear(); confetti.clear(); winLineProg = 0; endAlpha = 0;
        if (winTimer     != null) winTimer.stop();
        if (winLineTimer != null) winLineTimer.stop();
        if (endFadeTimer != null) endFadeTimer.stop();
        repaint();
    }
    @Override public void onAiThinking(boolean t)   { aiThinking = t; repaint(); }

    // ── Animations ────────────────────────────────────────────────────────────

    private void startDropAnim(int col, int row, int pid) {
        animating = true; animCol = col; animRow = row; animPid = pid;
        recalcBoard();
        animY = boardY - cellSize;
        animTargetY = cy(row) + discPad;
        animVel = 0f; bounceCount = 0;

        if (animTimer != null && animTimer.isRunning()) animTimer.stop();
        animTimer = new Timer(Constants.ANIMATION_DELAY_MS, e -> {
            animVel += 1.6f;
            animY   += animVel;
            if (animY >= animTargetY) {
                animY = animTargetY;
                boolean bounce = GameSettings.getInstance().isBounceAnim();
                if (bounce && bounceCount < 2 && animVel > 5f) {
                    animVel = -animVel * 0.30f; bounceCount++;
                    SoundManager.getInstance().playBounce();
                } else {
                    animVel = 0; animating = false;
                    ((Timer)e.getSource()).stop();
                    controller.onAnimationComplete(col, row);
                }
            }
            repaint();
        });
        animTimer.start();
    }

    private void startWinAnim() {
        winParticles.clear(); confetti.clear(); winLineProg = 0;

        Board board = controller.getBoard();
        for (int[] pos : board.getWinningCells()) {
            int pcx = cx(pos[1]) + cellSize/2, pcy = cy(pos[0]) + cellSize/2;
            Color pc = ThemeManager.getPlayerColor(board.getCell(pos[0], pos[1]).getOccupiedBy());
            for (int i = 0; i < 20; i++) winParticles.add(new WinParticle(pcx, pcy, pc));
        }

        Color[] cc = {ThemeManager.getPlayer1Color(), ThemeManager.getPlayer2Color(),
                      ThemeManager.getAccentColor(), Color.WHITE, new Color(255,230,0),
                      new Color(255,120,0), new Color(180,80,255)};
        for (int i = 0; i < 100; i++)
            confetti.add(new ConfettiPiece(rand.nextInt(getWidth()), -20, cc[rand.nextInt(cc.length)]));

        if (winLineTimer != null) winLineTimer.stop();
        winLineTimer = new Timer(14, e -> {
            winLineProg = Math.min(1f, winLineProg + 0.05f);
            if (winLineProg >= 1f) ((Timer)e.getSource()).stop();
            repaint();
        });
        winLineTimer.start();

        if (winTimer != null) winTimer.stop();
        winTimer = new Timer(16, e -> {
            winFlash += 0.038f;
            winParticles.forEach(WinParticle::update);
            winParticles.removeIf(p -> p.alpha <= 0);
            confetti.forEach(ConfettiPiece::update);
            confetti.removeIf(p -> p.alpha <= 0 || p.y > getHeight() + 20);
            repaint();
        });
        winTimer.start();
    }

    private void startEndFade() {
        endAlpha = 0;
        if (endFadeTimer != null) endFadeTimer.stop();
        endFadeTimer = new Timer(16, e -> {
            endAlpha = Math.min(1f, endAlpha + 0.04f);
            if (endAlpha >= 1f) ((Timer)e.getSource()).stop();
            repaint();
        });
        endFadeTimer.start();
    }

    public boolean isAnimating() { return animating; }

    private int clamp(int v, int mn, int mx) { return Math.max(mn, Math.min(mx, v)); }

    // ── Inner classes ─────────────────────────────────────────────────────────

    private class WinParticle {
        float x, y, vx, vy, alpha; Color c; int sz;
        WinParticle(float cx, float cy, Color col) {
            x=cx; y=cy; c=col;
            float a=rand.nextFloat()*(float)(Math.PI*2), sp=2f+rand.nextFloat()*6f;
            vx=(float)(Math.cos(a)*sp); vy=(float)(Math.sin(a)*sp)-3f;
            alpha=1f; sz=5+rand.nextInt(10);
        }
        void update() { x+=vx; y+=vy; vy+=0.20f; alpha-=0.016f; }
    }

    private class ConfettiPiece {
        float x, y, vx, vy, angle, spin, alpha; Color c; int w, h;
        ConfettiPiece(float cx, float cy, Color col) {
            x=cx; y=cy; c=col;
            vx=(rand.nextFloat()-.5f)*5f; vy=1.5f+rand.nextFloat()*3.5f;
            angle=rand.nextFloat()*(float)(Math.PI*2); spin=(rand.nextFloat()-.5f)*.20f;
            alpha=1f; w=5+rand.nextInt(9); h=3+rand.nextInt(6);
        }
        void update() { x+=vx; y+=vy; vy+=0.09f; angle+=spin; alpha-=0.011f; }
    }
}
