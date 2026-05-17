package model;
import utils.Constants;
import java.util.*;

public class Board {
    private final Cell[][] grid;
    private final int rows, cols;
    private List<int[]> winningCells = new ArrayList<>();
    private List<int[]> moveHistory  = new ArrayList<>();

    public Board(){ rows=Constants.ROWS; cols=Constants.COLS; grid=new Cell[rows][cols]; initGrid(); }

    private void initGrid(){ for(int r=0;r<rows;r++) for(int c=0;c<cols;c++) grid[r][c]=new Cell(r,c); }

    public void reset(){ winningCells.clear(); moveHistory.clear(); for(int r=0;r<rows;r++) for(int c=0;c<cols;c++) grid[r][c].reset(); }

    public boolean dropDisc(int col,int pid){
        if(col<0||col>=cols) return false;
        for(int r=rows-1;r>=0;r--){ if(grid[r][col].isEmpty()){ grid[r][col].setOccupiedBy(pid); moveHistory.add(new int[]{r,col,pid}); return true; } }
        return false;
    }

    public int undoLastMove(){
        if(moveHistory.isEmpty()) return -1;
        int[] last=moveHistory.remove(moveHistory.size()-1);
        grid[last[0]][last[1]].reset();
        clearWinCells();
        return last[1];
    }

    private void clearWinCells(){ for(int[] p:winningCells) grid[p[0]][p[1]].setWinningCell(false); winningCells.clear(); }

    public int  getDropRow(int col){ if(col<0||col>=cols) return -1; for(int r=rows-1;r>=0;r--) if(grid[r][col].isEmpty()) return r; return -1; }
    public boolean isColumnFull(int col){ return !grid[0][col].isEmpty(); }
    public boolean isBoardFull(){ for(int c=0;c<cols;c++) if(!isColumnFull(c)) return false; return true; }

    public boolean checkWin(int pid){
        clearWinCells();
        for(int r=0;r<rows;r++)       for(int c=0;c<=cols-4;c++) if(line(pid,r,c,0,1)) return true;
        for(int r=0;r<=rows-4;r++)    for(int c=0;c<cols;c++)    if(line(pid,r,c,1,0)) return true;
        for(int r=0;r<=rows-4;r++)    for(int c=0;c<=cols-4;c++) if(line(pid,r,c,1,1)) return true;
        for(int r=3;r<rows;r++)       for(int c=0;c<=cols-4;c++) if(line(pid,r,c,-1,1)) return true;
        return false;
    }

    private boolean line(int pid,int sr,int sc,int dr,int dc){
        List<int[]> cells=new ArrayList<>();
        for(int i=0;i<4;i++){ int r=sr+i*dr,c=sc+i*dc; if(grid[r][c].getOccupiedBy()!=pid) return false; cells.add(new int[]{r,c}); }
        winningCells=cells; for(int[] p:cells) grid[p[0]][p[1]].setWinningCell(true); return true;
    }

    public int scorePosition(int pid,int oid){
        int score=0; int cc=cols/2;
        for(int r=0;r<rows;r++) if(grid[r][cc].getOccupiedBy()==pid) score+=3;
        for(int r=0;r<rows;r++)     for(int c=0;c<=cols-4;c++) score+=evalWin(pid,oid,r,c,0,1);
        for(int r=0;r<=rows-4;r++) for(int c=0;c<cols;c++)    score+=evalWin(pid,oid,r,c,1,0);
        for(int r=0;r<=rows-4;r++) for(int c=0;c<=cols-4;c++) score+=evalWin(pid,oid,r,c,1,1);
        for(int r=3;r<rows;r++)    for(int c=0;c<=cols-4;c++) score+=evalWin(pid,oid,r,c,-1,1);
        return score;
    }

    private int evalWin(int pid,int oid,int r,int c,int dr,int dc){
        int p=0,o=0,e=0;
        for(int i=0;i<4;i++){ int v=grid[r+i*dr][c+i*dc].getOccupiedBy(); if(v==pid) p++; else if(v==oid) o++; else e++; }
        if(p==4) return 100; if(p==3&&e==1) return 5; if(p==2&&e==2) return 2; if(o==3&&e==1) return -4; return 0;
    }

    public Cell        getCell(int r,int c)  { return grid[r][c]; }
    public int         getRows()             { return rows; }
    public int         getCols()             { return cols; }
    public List<int[]> getWinningCells()     { return winningCells; }
    public int         getMoveCount()        { return moveHistory.size(); }
    public boolean     canUndo()             { return !moveHistory.isEmpty(); }

    public int[][] copyGrid(){ int[][] g=new int[rows][cols]; for(int r=0;r<rows;r++) for(int c=0;c<cols;c++) g[r][c]=grid[r][c].getOccupiedBy(); return g; }
    public void setGrid(int[][] d){ for(int r=0;r<rows;r++) for(int c=0;c<cols;c++) grid[r][c].setOccupiedBy(d[r][c]); }
    public List<Integer> getValidColumns(){ List<Integer> v=new ArrayList<>(); for(int c=0;c<cols;c++) if(!isColumnFull(c)) v.add(c); return v; }
}
