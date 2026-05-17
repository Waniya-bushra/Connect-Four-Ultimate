package model;
import java.awt.Color;
public class HumanPlayer extends Player {
    public HumanPlayer(int id, String name, Color color){ super(id,name,color); }
    @Override public boolean isHuman(){ return true; }
    @Override public int getMove(Board board){ return -1; }
}
