package main;
import gui.GameFrame;
import javax.swing.*;
public class Main {
    public static void main(String[] args){
        try{ UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }catch(Exception ignored){}
        SwingUtilities.invokeLater(GameFrame::new);
    }
}
