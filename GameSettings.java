package utils;

public class GameSettings {
    private static GameSettings instance;
    private ThemeManager.Theme theme = ThemeManager.Theme.DARK;
    private int  aiDifficulty      = Constants.AI_MEDIUM;
    private boolean soundEnabled   = true;
    private String player1Name     = "Player 1";
    private String player2Name     = "Player 2";
    private boolean timerEnabled   = false;
    private int turnTimerSeconds   = 30;
    private int seriesMode         = Constants.SERIES_NONE;
    private boolean showColNums    = true;
    private boolean bounceAnim     = true;
    private boolean showMoveCount  = true;
    private GameSettings() {}

    public static GameSettings getInstance() { if(instance==null) instance=new GameSettings(); return instance; }

    public ThemeManager.Theme getTheme()      { return theme; }
    public void setTheme(ThemeManager.Theme t){ theme=t; ThemeManager.setTheme(t); }
    public int  getAiDifficulty()             { return aiDifficulty; }
    public void setAiDifficulty(int d)        { aiDifficulty=d; }
    public boolean isSoundEnabled()           { return soundEnabled; }
    public void setSoundEnabled(boolean b)    { soundEnabled=b; }
    public String getPlayer1Name()            { return player1Name; }
    public void setPlayer1Name(String n)      { player1Name=(n==null||n.trim().isEmpty())?"Player 1":n.trim(); }
    public String getPlayer2Name()            { return player2Name; }
    public void setPlayer2Name(String n)      { player2Name=(n==null||n.trim().isEmpty())?"Player 2":n.trim(); }
    public boolean isTimerEnabled()           { return timerEnabled; }
    public void setTimerEnabled(boolean b)    { timerEnabled=b; }
    public int  getTurnTimerSeconds()         { return turnTimerSeconds; }
    public void setTurnTimerSeconds(int s)    { turnTimerSeconds=s; }
    public int  getSeriesMode()               { return seriesMode; }
    public void setSeriesMode(int m)          { seriesMode=m; }
    public boolean isShowColNums()            { return showColNums; }
    public void setShowColNums(boolean b)     { showColNums=b; }
    public boolean isBounceAnim()             { return bounceAnim; }
    public void setBounceAnim(boolean b)      { bounceAnim=b; }
    public boolean isShowMoveCount()          { return showMoveCount; }
    public void setShowMoveCount(boolean b)   { showMoveCount=b; }

    public String getDifficultyName() { return switch(aiDifficulty){ case Constants.AI_EASY->"Easy"; case Constants.AI_HARD->"Hard"; default->"Medium"; }; }
    public String getSeriesName()     { return switch(seriesMode){ case Constants.SERIES_BO3->"Best of 3"; case Constants.SERIES_BO5->"Best of 5"; default->"Single Game"; }; }
}
