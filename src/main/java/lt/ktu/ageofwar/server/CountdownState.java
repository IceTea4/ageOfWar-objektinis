package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;

/** State - ConcreteState: both players are in; counts down before the match begins. */
public class CountdownState implements GameState {
    public static final double COUNTDOWN_SECONDS = 3;

    private double remaining = COUNTDOWN_SECONDS;

    @Override
    public GamePhase phase() {
        return GamePhase.COUNTDOWN;
    }

    @Override
    public boolean allowsPlayerActions() {
        return false;
    }

    @Override
    public void start(Game game) {
        // Already starting.
    }

    @Override
    public void tick(Game game, double dt) {
        remaining -= dt;
        if (remaining <= 0) {
            game.changeState(new RunningState());
            game.notifyGameStarted();
        }
    }

    @Override
    public void playerJoined(Game game) {
        // Both players are already in.
    }

    @Override
    public boolean abort(Game game) {
        game.changeState(new OverState());
        return true;
    }

    @Override
    public int secondsUntilStart() {
        return (int) Math.ceil(Math.max(0, remaining));
    }
}
