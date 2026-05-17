package gui;

import controller.SoundManager;
import utils.*;
import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {

    private GameFrame frame;
    private GameSettings gs;
    private JTextField p1Field, p2Field;
    private JComboBox<String> themeBox, diffBox, seriesBox;
    private JCheckBox soundCb, timerCb, colNumCb, bounceCb, moveCb;
    private JSlider timerSlider;
    private JLabel timerLbl;
    private JPanel previewPanel;

    public SettingsPanel(GameFrame frame) {
        this.frame = frame; this.gs = GameSettings.getInstance();
        setOpaque(false); setLayout(null); buildUI();
    }

    private void buildUI() {
        int w = getPreferredWidth();

        // Title
        JLabel title = new JLabel("⚙  SETTINGS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(ThemeManager.getTextColor());
        title.setBounds(0, 16, w, 44);
        add(title);

        // Separator
        JPanel sep = new JPanel(){ @Override protected void paintComponent(Graphics g){ Graphics2D g2=(Graphics2D)g.create(); g2.setColor(ThemeManager.getAccentColor()); g2.fillRect(0,0,getWidth(),2); g2.dispose(); } };
        sep.setOpaque(false); sep.setBounds(40, 62, w-80, 2); add(sep);

        int c1=40, c2=w/2+10, y=78, rh=56;

        // Section: Player Names
        sectionHead("👤  Player Names", c1, y, w); y+=26;
        p1Field = textField(gs.getPlayer1Name(), c1, y, (w/2-c1-20));
        p2Field = textField(gs.getPlayer2Name(), c2, y, (w-c2-40));
        y += rh;

        // Section: Theme
        sectionHead("🎨  Theme", c1, y, w); y+=26;
        themeBox = combo(new String[]{"Dark","Neon","Classic"}, c1, y, 180);
        themeBox.setSelectedIndex(gs.getTheme().ordinal());
        themeBox.addActionListener(e -> { ThemeManager.setTheme(ThemeManager.Theme.values()[themeBox.getSelectedIndex()]); if(previewPanel!=null) previewPanel.repaint(); });

        // Theme preview
        previewPanel = new JPanel(){ @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ThemeManager.getBgColor()); g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
            g2.setColor(ThemeManager.getBoardColor()); g2.fillRoundRect(5,5,getWidth()-10,getHeight()-10,10,10);
            int ds=22,gap=28,sx=10,sy=14; int[] pids={1,2,1,0,2,1,0,0,1};
            for(int i=0;i<Math.min(pids.length,(getWidth()-10)/gap);i++){
                Color c=pids[i]==0?ThemeManager.getCellColor():ThemeManager.getPlayerColor(pids[i]);
                GradientPaint gp=new GradientPaint(sx+i*gap,sy,c.brighter(),sx+i*gap+ds,sy+ds,c.darker());
                g2.setPaint(gp); g2.fillOval(sx+i*gap,sy,ds,ds);
            }
            g2.setColor(ThemeManager.getAccentColor()); g2.setStroke(new BasicStroke(2f)); g2.drawRoundRect(1,1,getWidth()-2,getHeight()-2,12,12);
            g2.dispose();
        }};
        previewPanel.setOpaque(false); previewPanel.setBounds(c1+195, y, w-c2-30, 52); add(previewPanel);
        y += rh;

        // Section: AI Difficulty
        sectionHead("🤖  AI Difficulty", c1, y, w); y+=26;
        diffBox = combo(new String[]{"Easy","Medium","Hard"}, c1, y, 180);
        diffBox.setSelectedIndex(gs.getAiDifficulty()==Constants.AI_EASY?0:gs.getAiDifficulty()==Constants.AI_HARD?2:1);
        y += rh;

        // Section: Series Mode
        sectionHead("🏆  Series Mode", c1, y, w); y+=26;
        seriesBox = combo(new String[]{"Single Game","Best of 3","Best of 5"}, c1, y, 180);
        seriesBox.setSelectedIndex(gs.getSeriesMode()==Constants.SERIES_BO3?1:gs.getSeriesMode()==Constants.SERIES_BO5?2:0);
        y += rh;

        // Section: Timer
        sectionHead("⏱  Turn Timer", c1, y, w); y+=26;
        timerCb = checkBox("Enable turn timer", gs.isTimerEnabled(), c1, y);
        timerLbl = new JLabel("Seconds: "+gs.getTurnTimerSeconds());
        timerLbl.setFont(new Font("Segoe UI",Font.PLAIN,12)); timerLbl.setForeground(new Color(140,155,195));
        timerLbl.setBounds(c1+175, y+4, 160, 20); add(timerLbl);
        y += 30;
        timerSlider = new JSlider(5, 60, gs.getTurnTimerSeconds());
        timerSlider.setBounds(c1, y, w/2-20, 28); timerSlider.setOpaque(false);
        timerSlider.addChangeListener(e->timerLbl.setText("Seconds: "+timerSlider.getValue()));
        add(timerSlider);
        y += 44;

        // Right column — Visual/Audio options
        int ry = 78;
        sectionHead("✨  Visual Options", c2, ry, w); ry+=26;
        colNumCb = checkBox("Show column numbers",    gs.isShowColNums(),    c2, ry); ry+=32;
        bounceCb = checkBox("Disc bounce animation",  gs.isBounceAnim(),     c2, ry); ry+=32;
        moveCb   = checkBox("Show move counter",      gs.isShowMoveCount(),  c2, ry); ry+=48;

        sectionHead("🔊  Audio", c2, ry, w); ry+=26;
        soundCb  = checkBox("Sound effects",          gs.isSoundEnabled(),   c2, ry); ry+=48;

        // Buttons
        int btnY = Math.max(y, ry) + 20;
        RoundedButton save = new RoundedButton("✔  Save & Apply");
        save.setBounds(w/2-260, btnY, 240, 48); save.addActionListener(e->{ SoundManager.getInstance().playClick(); saveAndBack(); }); add(save);

        RoundedButton cancel = new RoundedButton("✖  Cancel");
        cancel.setBaseColor(new Color(65,68,100)); cancel.setBounds(w/2+20, btnY, 240, 48);
        cancel.addActionListener(e->{ SoundManager.getInstance().playClick(); ThemeManager.setTheme(gs.getTheme()); frame.showMenu(); }); add(cancel);
    }

    private int getPreferredWidth() {
        // Use a fixed reference width for layout — actual sizing done by frame
        return Constants.WINDOW_WIDTH;
    }

    private void saveAndBack() {
        gs.setPlayer1Name(p1Field.getText()); gs.setPlayer2Name(p2Field.getText());
        gs.setTheme(ThemeManager.Theme.values()[themeBox.getSelectedIndex()]);
        int[] dv={Constants.AI_EASY,Constants.AI_MEDIUM,Constants.AI_HARD};
        gs.setAiDifficulty(dv[diffBox.getSelectedIndex()]);
        int[] sv={Constants.SERIES_NONE,Constants.SERIES_BO3,Constants.SERIES_BO5};
        gs.setSeriesMode(sv[seriesBox.getSelectedIndex()]);
        gs.setSoundEnabled(soundCb.isSelected()); gs.setTimerEnabled(timerCb.isSelected());
        gs.setTurnTimerSeconds(timerSlider.getValue());
        gs.setShowColNums(colNumCb.isSelected()); gs.setBounceAnim(bounceCb.isSelected());
        gs.setShowMoveCount(moveCb.isSelected());
        ThemeManager.setTheme(gs.getTheme()); frame.showMenu();
    }

    private void sectionHead(String text, int x, int y, int w) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,13));
        l.setForeground(ThemeManager.getAccentColor()); l.setBounds(x,y,w-x-10,22); add(l);
    }

    private JTextField textField(String val, int x, int y, int w) {
        JTextField f = new JTextField(val){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(22,26,44)); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(ThemeManager.getAccentColor()); g2.setStroke(new BasicStroke(1.5f)); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                super.paintComponent(g); g2.dispose();
            }
        };
        f.setOpaque(false); f.setForeground(ThemeManager.getTextColor()); f.setCaretColor(ThemeManager.getTextColor());
        f.setFont(new Font("Segoe UI",Font.PLAIN,14)); f.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        f.setBounds(x,y,w,38); add(f); return f;
    }

    private JComboBox<String> combo(String[] items, int x, int y, int w) {
        JComboBox<String> b=new JComboBox<>(items);
        b.setBackground(new Color(22,26,44)); b.setForeground(ThemeManager.getTextColor());
        b.setFont(new Font("Segoe UI",Font.PLAIN,14)); b.setBounds(x,y,w,38); add(b); return b;
    }

    private JCheckBox checkBox(String text, boolean sel, int x, int y) {
        JCheckBox cb=new JCheckBox(text,sel); cb.setOpaque(false);
        cb.setForeground(ThemeManager.getTextColor()); cb.setFont(new Font("Segoe UI",Font.PLAIN,13));
        cb.setBounds(x,y,280,26); add(cb); return cb;
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint bg=new GradientPaint(0,0,ThemeManager.getBgColor(),getWidth(),getHeight(),ThemeManager.getBoardColor().darker());
        g2.setPaint(bg); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
        super.paintComponent(g);
    }
}
