package controller;

/**
 * Observer interface — implemented by GUI panels that need to react to game events.
 */
public interface GameListener {
    void onStateChanged();
    void onAnimationFrame();
    void onGameOver();
    default void onTimerTick(int secondsLeft) {}
}
