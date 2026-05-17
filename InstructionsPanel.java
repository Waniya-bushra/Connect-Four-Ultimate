package gui;

import controller.SoundManager;
import utils.*;
import javax.swing.*;
import java.awt.*;

public class InstructionsPanel extends JPanel {
    private GameFrame frame;

    public InstructionsPanel(GameFrame frame){ this.frame=frame; setOpaque(false); setLayout(null); buildUI(); }

    private void buildUI(){
        int w=Constants.WINDOW_WIDTH;

        JLabel title=new JLabel("📖  HOW TO PLAY",SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI",Font.BOLD,32)); title.setForeground(ThemeManager.getTextColor());
        title.setBounds(0,16,w,44); add(title);

        JPanel sep=new JPanel(){ @Override protected void paintComponent(Graphics g){ Graphics2D g2=(Graphics2D)g.create(); g2.setColor(ThemeManager.getAccentColor()); g2.fillRect(0,0,getWidth(),2); g2.dispose(); } };
        sep.setOpaque(false); sep.setBounds(40,62,w-80,2); add(sep);

        Object[][] rows={
            {"🎯","Objective","Connect four of your discs in a row — horizontally, vertically, or diagonally — before your opponent does!"},
            {"🖱️","Controls","Click any column to drop your disc. It falls to the lowest empty row. Players take turns alternating."},
            {"🤖","AI Levels","Easy: mostly random.  Medium: Minimax depth 4.  Hard: Minimax depth 7 with alpha-beta pruning."},
            {"📊","Series Mode","Choose Best of 3 or Best of 5 in Settings. Win pips appear above the board."},
            {"⌨️","Shortcuts","R = Restart   U = Undo   N = Next Round   M / Esc = Menu"},
            {"🏆","Scoring","Wins, losses and draw stats tracked per session. Win streak 🔥 shown on player card."},
            {"↩️","Undo","Undo your last move anytime during play. In PvAI mode, undoes both your move and the AI's."},
        };

        int y=74;
        for(Object[] row:rows){
            // Card background
            JPanel card=new JPanel(null){ @Override protected void paintComponent(Graphics g){ Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); g2.setColor(new Color(0,0,0,50)); g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12); g2.setColor(new Color(255,255,255,8)); g2.setStroke(new BasicStroke(1f)); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12); g2.dispose(); super.paintComponent(g); } };
            card.setOpaque(false); card.setBounds(36,y,w-72,60); add(card);

            JLabel icon=new JLabel(row[0]+" "+row[1]); icon.setFont(new Font("Segoe UI",Font.BOLD,14));
            icon.setForeground(ThemeManager.getAccentColor()); icon.setBounds(14,8,w,22); card.add(icon);

            String html="<html><body style='width:"+(w-130)+"px;font-family:Segoe UI;font-size:12px;color:rgb(185,198,228);'>"+row[2]+"</body></html>";
            JLabel body=new JLabel(html); body.setBounds(14,28,w-100,28); card.add(body);

            y+=68;
        }

        RoundedButton back=new RoundedButton("← Back to Menu");
        back.setBounds((w-240)/2,y+12,240,48);
        back.addActionListener(e->{SoundManager.getInstance().playClick();frame.showMenu();}); add(back);
    }

    @Override protected void paintComponent(Graphics g){
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint bg=new GradientPaint(0,0,ThemeManager.getBgColor(),getWidth(),getHeight(),ThemeManager.getBoardColor().darker());
        g2.setPaint(bg); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose(); super.paintComponent(g);
    }
}
