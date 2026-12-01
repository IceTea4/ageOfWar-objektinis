package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;

/** State - ConcreteState: the match is on. Gold flows, soldiers walk, towers shoot. */
public class RunningState implements GameState {
    @Override
    public GamePhase phase() {
        return GamePhase.RUNNING;
    }

    @Override
    public boolean allowsPlayerActions() {
        return true;
    }

    @Override
    public void start(Game game) {
        // Already running.
    }

    @Override
    public void tick(Game game, double dt) {
        game.simulate(dt);
        String winner = game.findWinner();
        if (winner != null) {
            game.changeState(new OverState());
            game.declareWinner(winner);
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
}
