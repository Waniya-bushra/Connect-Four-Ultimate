package gui;

import controller.SoundManager;
import utils.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.Timer;

public class MainMenu extends JPanel {
    private GameFrame frame;
    private Timer animTimer;
    private Random rand=new Random();
    private float time=0f;

    // Background stars
    private float[] starX=new float[120], starY=new float[120], starBright=new float[120], starSize=new float[120];

    // Floating discs
    private float[] dxR={.05f,.14f,.72f,.85f,.38f,.60f,.10f,.79f,.30f,.55f};
    private float[] dyR=new float[10];
    private float[] dSpd={.35f,.55f,.42f,.65f,.40f,.52f,.32f,.58f,.44f,.48f};
    private int[]   dSz ={48,32,52,26,40,30,24,44,36,28};
    private int[]   dPid={1,2,1,2,1,2,1,2,1,2};
    private float[] dAlp=new float[10];

    private final java.util.List<RoundedButton> btns=new ArrayList<>();

    public MainMenu(GameFrame frame){
        this.frame=frame;
        setLayout(null); setOpaque(false);
        for(int i=0;i<starX.length;i++){ starX[i]=rand.nextFloat(); starY[i]=rand.nextFloat(); starBright[i]=rand.nextFloat(); starSize[i]=1+rand.nextFloat()*2.5f; }
        for(int i=0;i<dyR.length;i++){ dyR[i]=rand.nextFloat(); dAlp[i]=.25f+rand.nextFloat()*.4f; }
        startAnim();
    }

    private void startAnim(){
        animTimer=new Timer(16,e->{ time+=0.016f; for(int i=0;i<dyR.length;i++){ dyR[i]-=dSpd[i]/2000f; if(dyR[i]<-.08f) dyR[i]=1.06f; } repaint(); });
        animTimer.start();
    }

    public void stopAnimation(){ if(animTimer!=null) animTimer.stop(); }

    @Override public void doLayout(){ super.doLayout(); buildButtons(); }

    private void buildButtons(){
        for(RoundedButton b:btns) remove(b); btns.clear();
        int w=getWidth(),h=getHeight(); if(w==0||h==0) return;
        int cx=w/2;
        int btnW=clamp(w/4,250,320), btnH=clamp(h/15,46,56), gap=clamp(h/60,10,16);
        int startY=(int)(h*.40f);

        String[][] items={{"Player vs Player",""},{"Player vs AI",""},{"Settings",""},{"How to Play",""},{"Exit",""}};
        for(int i=0;i<items.length;i++){
            RoundedButton b=new RoundedButton(items[i][0]);
            b.setFont(new Font("Segoe UI",Font.BOLD,clamp(btnH/3,14,17)));
            b.setBounds(cx-btnW/2, startY+i*(btnH+gap), btnW, btnH);
            if(i==items.length-1) b.setBaseColor(new Color(180,35,50));
            final int idx=i;
            b.addActionListener(e->{ SoundManager.getInstance().playClick(); onBtn(idx); });
            add(b); btns.add(b);
        }
        revalidate(); repaint();
    }

    private void onBtn(int i){
        switch(i){
            case 0->frame.startGame(controller.GameController.GameMode.PVP);
            case 1->frame.startGame(controller.GameController.GameMode.PVA);
            case 2->frame.showSettings();
            case 3->frame.showInstructions();
            case 4->System.exit(0);
        }
    }

    @Override protected void paintComponent(Graphics g){
        Graphics2D g2=(Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
        int w=getWidth(),h=getHeight(),cx=w/2;

        // Deep space background
        GradientPaint bg=new GradientPaint(cx,0,ThemeManager.getBgColor().darker(),cx,h,ThemeManager.getBoardColor().darker());
        g2.setPaint(bg); g2.fillRect(0,0,w,h);

        // Subtle radial glow center
        Color ac=ThemeManager.getAccentColor();
        for(int i=8;i>=1;i--){
            int a=(int)(18*(9-i)/8f);
            g2.setColor(new Color(ac.getRed(),ac.getGreen(),ac.getBlue(),a));
            int r=i*Math.min(w,h)/7;
            g2.fillOval(cx-r,h/2-r,r*2,r*2);
        }

        // Stars
        for(int i=0;i<starX.length;i++){
            float pulse=(float)(.5+.5*Math.sin(time*1.5f+i*0.8f));
            int a=(int)(starBright[i]*pulse*200);
            g2.setColor(new Color(200,210,255,a));
            int sx=(int)(starX[i]*w), sy=(int)(starY[i]*h);
            float sz=starSize[i];
            g2.fillOval((int)(sx-sz/2),(int)(sy-sz/2),(int)sz,(int)sz);
        }

        // Subtle grid
        g2.setColor(new Color(255,255,255,10)); g2.setStroke(new BasicStroke(1f));
        for(int x=0;x<w;x+=70) g2.drawLine(x,0,x,h);
        for(int y=0;y<h;y+=70) g2.drawLine(0,y,w,y);

        // Floating discs with glow
        for(int i=0;i<dyR.length;i++){
            int dx=(int)(dxR[i]*w), dy=(int)(dyR[i]*h), ds=dSz[i];
            Color dc=ThemeManager.getPlayerColor(dPid[i]);
            float pulse=(float)(.7+.3*Math.sin(time*2f+i));
            int a=(int)(dAlp[i]*pulse*110);
            // Glow
            g2.setColor(new Color(dc.getRed(),dc.getGreen(),dc.getBlue(),(int)(a*.5)));
            g2.fillOval(dx-6,dy-6,ds+12,ds+12);
            // Disc
            GradientPaint dp=new GradientPaint(dx,dy,new Color(dc.getRed(),dc.getGreen(),dc.getBlue(),a+30),dx+ds,dy+ds,new Color(dc.getRed(),dc.getGreen(),dc.getBlue(),a));
            g2.setPaint(dp); g2.fillOval(dx,dy,ds,ds);
        }

        // Title glow
        Font tf=new Font("Segoe UI",Font.BOLD,clamp(w/16,38,66));
        g2.setFont(tf); FontMetrics fm=g2.getFontMetrics();
        String title="CONNECT FOUR";
        int tx=cx-fm.stringWidth(title)/2;
        int ty=(int)(h*.16f)+fm.getAscent();
        // Outer glow
        for(int i=6;i>=1;i--){
            g2.setColor(new Color(ac.getRed(),ac.getGreen(),ac.getBlue(),(int)(22*(7-i)/6f)));
            g2.drawString(title,tx-i,ty); g2.drawString(title,tx+i,ty);
            g2.drawString(title,tx,ty-i); g2.drawString(title,tx,ty+i);
        }
        // Shadow
        g2.setColor(new Color(0,0,0,140)); g2.drawString(title,tx+3,ty+4);
        // Gradient text
        GradientPaint tg=new GradientPaint(tx,ty-fm.getAscent(),ThemeManager.getPlayer1Color(),tx+fm.stringWidth(title),ty,ThemeManager.getPlayer2Color());
        g2.setPaint(tg); g2.drawString(title,tx,ty);

        // Subtitle
        Font sf=new Font("Segoe UI",Font.BOLD,clamp(w/70,12,16));
        g2.setFont(sf); FontMetrics sfm=g2.getFontMetrics();
        String sub="✦  ULTIMATE EDITION  ✦";
        g2.setColor(new Color(ac.getRed(),ac.getGreen(),ac.getBlue(),200));
        g2.drawString(sub,cx-sfm.stringWidth(sub)/2,(int)(h*.23f));

        // Disc row
        int drs=clamp(w/36,20,32), drg=drs+10, drn=7;
        int rowW=drn*drg-10, rowX=cx-rowW/2, rowY=(int)(h*.28f);
        int[] rp={1,2,1,2,1,2,1};
        for(int i=0;i<drn;i++){
            int rx=rowX+i*drg;
            Color dc=ThemeManager.getPlayerColor(rp[i]);
            // Glow
            g2.setColor(new Color(dc.getRed(),dc.getGreen(),dc.getBlue(),50));
            g2.fillOval(rx-4,rowY-4,drs+8,drs+8);
            // Disc
            GradientPaint dp2=new GradientPaint(rx,rowY,dc.brighter(),rx+drs,rowY+drs,dc.darker());
            g2.setPaint(dp2); g2.fillOval(rx,rowY,drs,drs);
            // Shine
            g2.setColor(new Color(255,255,255,70)); g2.fillOval(rx+drs/4,rowY+drs/8,drs*3/5,drs*2/5);
        }

        // Bottom info
        g2.setFont(new Font("Segoe UI",Font.PLAIN,12)); g2.setColor(new Color(90,100,135));
        String inf="Theme: "+ThemeManager.getTheme().name()+"   AI: "+GameSettings.getInstance().getDifficultyName()+"   Mode: "+GameSettings.getInstance().getSeriesName();
        g2.drawString(inf,cx-g2.getFontMetrics().stringWidth(inf)/2,h-46);
        g2.setColor(new Color(55,62,90));
        String ver="v2.0  |  Connect Four Ultimate  |  OOP Java Swing Project";
        g2.drawString(ver,cx-g2.getFontMetrics().stringWidth(ver)/2,h-26);

        g2.dispose();
    }

    private int clamp(int v,int mn,int mx){ return Math.max(mn,Math.min(mx,v)); }
}
