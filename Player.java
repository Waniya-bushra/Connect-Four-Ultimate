package model;
import java.awt.Color;

public abstract class Player {
    private final int id;
    private String name;
    private Color color;
    private int wins, losses, draws, winStreak;

    public Player(int id, String name, Color color){ this.id=id; this.name=name; this.color=color; }

    public abstract boolean isHuman();
    public abstract int getMove(Board board);

    public void recordWin()  { wins++; winStreak++; }
    public void recordLoss() { losses++; winStreak=0; }
    public void recordDraw() { draws++; winStreak=0; }
    public void resetStats() { wins=0; losses=0; draws=0; winStreak=0; }

    public int    getId()        { return id; }
    public String getName()      { return name; }
    public void   setName(String n){ name=n; }
    public Color  getColor()     { return color; }
    public void   setColor(Color c){ color=c; }
    public int    getWins()      { return wins; }
    public int    getLosses()    { return losses; }
    public int    getDraws()     { return draws; }
    public int    getWinStreak() { return winStreak; }
}
