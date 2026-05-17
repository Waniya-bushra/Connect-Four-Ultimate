package model;
import utils.Constants;
import java.awt.Color;
import java.util.*;

public class AIPlayer extends Player {
    private final int difficulty;
    private final Random rand = new Random();

    public AIPlayer(int id,String name,Color color,int difficulty){ super(id,name,color); this.difficulty=difficulty; }
    @Override public boolean isHuman(){ return false; }

    @Override public int getMove(Board board){
        return switch(difficulty){
            case Constants.AI_EASY -> randomMove(board);
            case Constants.AI_HARD -> bestMove(board,Constants.AI_HARD);
            default                -> bestMove(board,Constants.AI_MEDIUM);
        };
    }

    private int randomMove(Board board){
        List<Integer> v=board.getValidColumns(); if(v.isEmpty()) return -1;
        if(rand.nextInt(10)<3){ int s=bestMove(board,2); if(s>=0) return s; }
        return v.get(rand.nextInt(v.size()));
    }

    private int bestMove(Board board,int depth){
        int opp=(getId()==Constants.PLAYER_ONE)?Constants.PLAYER_TWO:Constants.PLAYER_ONE;
        int best=Integer.MIN_VALUE,col=board.getValidColumns().get(0);
        for(int c:board.getValidColumns()){
            int[][] snap=board.copyGrid(); board.dropDisc(c,getId());
            int score=minimax(board,depth-1,Integer.MIN_VALUE,Integer.MAX_VALUE,false,opp);
            board.setGrid(snap); if(score>best){best=score;col=c;}
        }
        return col;
    }

    private int minimax(Board board,int depth,int alpha,int beta,boolean max,int opp){
        int myId=getId();
        if(board.checkWin(myId))  return 10000+depth;
        if(board.checkWin(opp))   return -10000-depth;
        if(board.isBoardFull()||depth==0) return board.scorePosition(myId,opp);
        List<Integer> v=board.getValidColumns();
        if(max){ int m=Integer.MIN_VALUE; for(int c:v){ int[][] s=board.copyGrid(); board.dropDisc(c,myId); int sc=minimax(board,depth-1,alpha,beta,false,opp); board.setGrid(s); m=Math.max(m,sc); alpha=Math.max(alpha,sc); if(beta<=alpha) break; } return m; }
        else   { int m=Integer.MAX_VALUE; for(int c:v){ int[][] s=board.copyGrid(); board.dropDisc(c,opp);  int sc=minimax(board,depth-1,alpha,beta,true, opp); board.setGrid(s); m=Math.min(m,sc); beta=Math.min(beta,sc);   if(beta<=alpha) break; } return m; }
    }
}
