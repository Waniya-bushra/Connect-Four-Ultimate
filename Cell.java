package model;
import utils.Constants;

public class Cell {
    private final int row, col;
    private int occupiedBy;
    private boolean winningCell;

    public Cell(int r, int c) { row=r; col=c; occupiedBy=Constants.EMPTY; }
    public void reset()       { occupiedBy=Constants.EMPTY; winningCell=false; }

    public int  getRow()             { return row; }
    public int  getCol()             { return col; }
    public int  getOccupiedBy()      { return occupiedBy; }
    public void setOccupiedBy(int v) { occupiedBy=v; }
    public boolean isEmpty()         { return occupiedBy==Constants.EMPTY; }
    public boolean isWinningCell()   { return winningCell; }
    public void setWinningCell(boolean w){ winningCell=w; }
}
