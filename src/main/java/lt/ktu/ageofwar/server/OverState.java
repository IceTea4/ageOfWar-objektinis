package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;

/** State - ConcreteState: the match has ended (a castle fell or a player left). Everything is frozen. */
public class OverState implements GameState {
    @Override
    public GamePhase phase() {
        return GamePhase.OVER;
    }

    @Override
    public boolean allowsPlayerActions() {
        return false;
    }

    @Override
    public void start(Game game) {
        // A rematch: fresh conditions, then the countdown again.
        game.prepareNewMatch();
        game.changeState(new CountdownState());
    }

    @Override
    public void tick(Game game, double dt) {
        // The final picture stays on screen.
    }

    @Override
    public void abort(Game game) {
        // Already over.
    }
}
