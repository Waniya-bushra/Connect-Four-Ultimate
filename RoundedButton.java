package gui;

import utils.ThemeManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedButton extends JButton {
    private Color base, hover, press;
    private boolean hovered=false, pressed=false;
    private float glow=0f;
    private Timer glowTimer;
    private String icon="";

    public RoundedButton(String text){ this(text,""); }

    public RoundedButton(String text, String icon){
        super(text); this.icon=icon;
        setOpaque(false); setContentAreaFilled(false);
        setBorderPainted(false); setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(utils.Constants.FONT_BUTTON);
        refreshColors();
        addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ hovered=true;  startGlow(true);  repaint(); }
            public void mouseExited(MouseEvent e) { hovered=false; pressed=false; startGlow(false); repaint(); }
            public void mousePressed(MouseEvent e){ pressed=true;  repaint(); }
            public void mouseReleased(MouseEvent e){pressed=false; repaint(); }
        });
    }

    public void refreshColors(){
        base=ThemeManager.getAccentColor();
        hover=base.brighter(); press=base.darker();
        repaint();
    }

    public void setBaseColor(Color c){ base=c; hover=c.brighter(); press=c.darker(); repaint(); }

    private void startGlow(boolean in){
        if(glowTimer!=null) glowTimer.stop();
        glowTimer=new Timer(14,e->{
            glow=in?Math.min(1f,glow+0.10f):Math.max(0f,glow-0.10f);
            repaint();
            if((in&&glow>=1f)||(!in&&glow<=0f))((Timer)e.getSource()).stop();
        }); glowTimer.start();
    }

    @Override protected void paintComponent(Graphics g){
        Graphics2D g2=(Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int w=getWidth(),h=getHeight(),arc=18;

        if(!isEnabled()){
            g2.setColor(new Color(35,38,58)); g2.fillRoundRect(0,0,w,h,arc,arc);
            g2.setFont(getFont()); g2.setColor(new Color(75,80,110));
            FontMetrics fm=g2.getFontMetrics();
            g2.drawString(getText(),(w-fm.stringWidth(getText()))/2,(h-fm.getHeight())/2+fm.getAscent());
            g2.dispose(); return;
        }

        // Outer glow
        if(glow>0){
            for(int i=6;i>=1;i--){
                int a=(int)(30*glow*(7-i)/6f);
                g2.setColor(new Color(base.getRed(),base.getGreen(),base.getBlue(),a));
                g2.fillRoundRect(-i*2,-i*2,w+i*4,h+i*4,arc+i*2,arc+i*2);
            }
        }

        // Shadow
        g2.setColor(new Color(0,0,0,80));
        g2.fillRoundRect(2,3,w,h,arc,arc);

        // Main fill gradient
        Color fill=pressed?press:(hovered?hover:base);
        GradientPaint gp=new GradientPaint(0,0,fill.brighter(),0,h,fill.darker());
        g2.setPaint(gp); g2.fillRoundRect(0,0,w,h,arc,arc);

        // Top sheen
        g2.setColor(new Color(255,255,255,40)); g2.fillRoundRect(3,3,w-6,h/2-2,arc-4,arc-4);

        // Border
        g2.setColor(new Color(255,255,255,60)); g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(1,1,w-2,h-2,arc,arc);

        // Text + icon
        g2.setFont(getFont()); g2.setColor(Color.WHITE);
        String label=(!icon.isEmpty()?icon+" ":"")+getText();
        FontMetrics fm=g2.getFontMetrics();
        int tx=(w-fm.stringWidth(label))/2, ty=(h-fm.getHeight())/2+fm.getAscent();
        g2.setColor(new Color(0,0,0,60)); g2.drawString(label,tx+1,ty+1);
        g2.setColor(Color.WHITE); g2.drawString(label,tx,ty);
        g2.dispose();
    }

    @Override public Dimension getPreferredSize(){
        FontMetrics fm=getFontMetrics(getFont());
        return new Dimension(fm.stringWidth((!icon.isEmpty()?icon+" ":"")+getText())+64,50);
    }
}
