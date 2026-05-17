package controller;

import model.*;
import utils.*;
import java.util.*;

public class GameController {
    public enum GameMode  { PVP, PVA }
    public enum GameState { MENU, PLAYING, ANIMATING, WIN, DRAW, SERIES_END }

    private Board board;
    private Player player1, player2, currentPlayer, winner, seriesWinner;
    private GameMode  gameMode;
    private GameState gameState = GameState.MENU;
    private List<GameListener> listeners = new ArrayList<>();

    private int seriesWinsP1, seriesWinsP2, seriesGames;
    private int turnTimeLeft;
    private javax.swing.Timer turnTimer;
    private boolean aiThinking = false;

    public interface GameListener {
        void onGameStateChanged(GameState state);
        void onTurnChanged(Player player);
        void onDiscDropped(int col, int row, int playerId);
        void onTimerTick(int secondsLeft);
        void onUndoPerformed();
        void onAiThinking(boolean thinking);
    }

    public void addListener(GameListener l)    { listeners.add(l); }
    public void removeListener(GameListener l) { listeners.remove(l); }

    public void startGame(GameMode mode) {
        gameMode = mode;
        GameSettings s = GameSettings.getInstance();
        ThemeManager.setTheme(s.getTheme());
        board = new Board();
        player1 = new HumanPlayer(Constants.PLAYER_ONE, s.getPlayer1Name(), ThemeManager.getPlayer1Color());
        player2 = (mode==GameMode.PVP)
            ? new HumanPlayer(Constants.PLAYER_TWO, s.getPlayer2Name(), ThemeManager.getPlayer2Color())
            : new AIPlayer(Constants.PLAYER_TWO, "AI ("+s.getDifficultyName()+")", ThemeManager.getPlayer2Color(), s.getAiDifficulty());
        seriesWinsP1=seriesWinsP2=seriesGames=0; seriesWinner=null;
        startNewRound();
    }

    private void startNewRound(){
        if(board==null) board=new Board(); else board.reset();
        currentPlayer=player1; winner=null; aiThinking=false;
        gameState=GameState.PLAYING;
        notifyAll_State(); notifyAll_Turn(); startTurnTimer();
    }

    public boolean makeMove(int col){
        if(gameState!=GameState.PLAYING) return false;
        if(board.isColumnFull(col)){ SoundManager.getInstance().playInvalid(); return false; }
        int row=board.getDropRow(col);
        stopTurnTimer(); gameState=GameState.ANIMATING;
        listeners.forEach(l->l.onDiscDropped(col,row,currentPlayer.getId()));
        return true;
    }

    public void onAnimationComplete(int col,int row){
        board.dropDisc(col,currentPlayer.getId());
        SoundManager.getInstance().playDrop();
        if(board.checkWin(currentPlayer.getId())){
            winner=currentPlayer; currentPlayer.recordWin(); getOpp(currentPlayer).recordLoss();
            seriesGames++;
            if(currentPlayer==player1) seriesWinsP1++; else seriesWinsP2++;
            int needed=GameSettings.getInstance().getSeriesMode()/2+1;
            int sm=GameSettings.getInstance().getSeriesMode();
            if(sm!=Constants.SERIES_NONE&&(seriesWinsP1>=needed||seriesWinsP2>=needed)){
                seriesWinner=(seriesWinsP1>=needed)?player1:player2;
                gameState=GameState.SERIES_END; SoundManager.getInstance().playSeriesWin();
            } else { gameState=GameState.WIN; SoundManager.getInstance().playWin(); }
            notifyAll_State();
        } else if(board.isBoardFull()){
            player1.recordDraw(); player2.recordDraw(); seriesGames++;
            gameState=GameState.DRAW; SoundManager.getInstance().playDraw(); notifyAll_State();
        } else { switchTurn(); }
    }

    public void undoMove(){
        if(gameState!=GameState.PLAYING&&gameState!=GameState.WIN) return;
        if(!board.canUndo()) return;
        board.undoLastMove();
        if(gameMode==GameMode.PVA&&board.canUndo()) board.undoLastMove();
        else if(gameMode==GameMode.PVP) currentPlayer=(currentPlayer==player1)?player2:player1;
        winner=null; gameState=GameState.PLAYING;
        listeners.forEach(l->l.onUndoPerformed()); notifyAll_Turn(); startTurnTimer();
    }

    private void switchTurn(){
        currentPlayer=(currentPlayer==player1)?player2:player1;
        gameState=GameState.PLAYING; notifyAll_Turn(); startTurnTimer();
        if(!currentPlayer.isHuman()){
            aiThinking=true; listeners.forEach(l->l.onAiThinking(true));
            javax.swing.Timer t=new javax.swing.Timer(700,e->{
                ((javax.swing.Timer)e.getSource()).stop();
                aiThinking=false; listeners.forEach(l->l.onAiThinking(false));
                if(gameState==GameState.PLAYING){ int c=currentPlayer.getMove(board); if(c>=0) makeMove(c); }
            }); t.setRepeats(false); t.start();
        }
    }

    private void startTurnTimer(){
        stopTurnTimer();
        if(!GameSettings.getInstance().isTimerEnabled()) return;
        turnTimeLeft=GameSettings.getInstance().getTurnTimerSeconds();
        turnTimer=new javax.swing.Timer(1000,e->{
            turnTimeLeft--; listeners.forEach(l->l.onTimerTick(turnTimeLeft));
            if(turnTimeLeft<=0){ stopTurnTimer(); switchTurn(); }
        }); turnTimer.start();
    }

    private void stopTurnTimer(){ if(turnTimer!=null&&turnTimer.isRunning()) turnTimer.stop(); }

    public void nextRound(){ if(gameState==GameState.WIN||gameState==GameState.DRAW) startNewRound(); }

    public void resetGame(){
        stopTurnTimer();
        seriesWinsP1=seriesWinsP2=seriesGames=0; seriesWinner=null;
        if(player1!=null) player1.resetStats();
        if(player2!=null) player2.resetStats();
        startNewRound();
    }

    private Player getOpp(Player p){ return p==player1?player2:player1; }
    private void notifyAll_State(){ listeners.forEach(l->l.onGameStateChanged(gameState)); }
    private void notifyAll_Turn() { listeners.forEach(l->l.onTurnChanged(currentPlayer)); }

    public Board     getBoard()          { return board; }
    public Player    getCurrentPlayer()  { return currentPlayer; }
    public Player    getPlayer1()        { return player1; }
    public Player    getPlayer2()        { return player2; }
    public Player    getWinner()         { return winner; }
    public Player    getSeriesWinner()   { return seriesWinner; }
    public GameState getGameState()      { return gameState; }
    public GameMode  getGameMode()       { return gameMode; }
    public int       getTurnTimeLeft()   { return turnTimeLeft; }
    public int       getSeriesWinsP1()   { return seriesWinsP1; }
    public int       getSeriesWinsP2()   { return seriesWinsP2; }
    public boolean   isAiThinking()      { return aiThinking; }
}
