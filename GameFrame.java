package gui;

import controller.GameController;
import controller.GameController.GameMode;
import utils.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class GameFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContainer;
    private MainMenu mainMenu;
    private GameScreen gameScreen;
    private SettingsPanel settingsPanel;
    private InstructionsPanel instructionsPanel;
    private GameController controller;

    private static final String CARD_MENU  = "MENU";
    private static final String CARD_GAME  = "GAME";
    private static final String CARD_SET   = "SETTINGS";
    private static final String CARD_HOW   = "HOW";

    public GameFrame(){
        controller = new GameController();
        setTitle("Connect Four Ultimate");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        setLocationRelativeTo(null);
        setBackground(ThemeManager.getBgColor());
        setIconImage(createIcon());

        cardLayout    = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(ThemeManager.getBgColor());

        mainMenu          = new MainMenu(this);
        settingsPanel     = new SettingsPanel(this);
        instructionsPanel = new InstructionsPanel(this);

        mainContainer.add(mainMenu,          CARD_MENU);
        mainContainer.add(settingsPanel,     CARD_SET);
        mainContainer.add(instructionsPanel, CARD_HOW);

        add(mainContainer);
        cardLayout.show(mainContainer, CARD_MENU);
        setVisible(true);
    }

    public void startGame(GameMode mode){
        if(gameScreen!=null){ mainContainer.remove(gameScreen); gameScreen.getGamePanel().stopTimers(); }
        mainMenu.stopAnimation();
        controller=new GameController(); controller.startGame(mode);
        gameScreen=new GameScreen(this,controller);
        mainContainer.add(gameScreen,CARD_GAME);
        cardLayout.show(mainContainer,CARD_GAME);
        gameScreen.requestFocusOnPanel();
    }

    public void showMenu(){
        mainContainer.remove(mainMenu); mainMenu=new MainMenu(this);
        mainContainer.add(mainMenu,CARD_MENU); cardLayout.show(mainContainer,CARD_MENU);
        mainMenu.revalidate(); mainMenu.repaint();
    }

    public void showSettings(){
        mainContainer.remove(settingsPanel); settingsPanel=new SettingsPanel(this);
        mainContainer.add(settingsPanel,CARD_SET); cardLayout.show(mainContainer,CARD_SET);
    }

    public void showInstructions(){
        mainContainer.remove(instructionsPanel); instructionsPanel=new InstructionsPanel(this);
        mainContainer.add(instructionsPanel,CARD_HOW); cardLayout.show(mainContainer,CARD_HOW);
    }

    private Image createIcon(){
        BufferedImage img=new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2=img.createGraphics(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Constants.DARK_BOARD); g2.fillRoundRect(0,0,32,32,8,8);
        g2.setColor(Constants.DARK_P1); g2.fillOval(3,3,12,12);
        g2.setColor(Constants.DARK_P2); g2.fillOval(17,3,12,12);
        g2.setColor(Constants.DARK_P2); g2.fillOval(3,17,12,12);
        g2.setColor(Constants.DARK_P1); g2.fillOval(17,17,12,12);
        g2.dispose(); return img;
    }
}
