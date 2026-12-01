package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;

/** State - ConcreteState: the lobby. Nothing moves until the second player joins. */
public class WaitingState implements GameState {
    @Override
    public GamePhase phase() {
        return GamePhase.WAITING;
    }

    @Override
    public boolean allowsPlayerActions() {
        return false;
    }

    @Override
    public void start(Game game) {
        game.prepareNewMatch();
        game.changeState(new CountdownState());
    }

    @Override
    public void tick(Game game, double dt) {
        // Nothing happens in the lobby.
    }

    @Override
    public void playerJoined(Game game) {
        // Already waiting for players.
    }

    @Override
    public boolean abort(Game game) {
        // No match is going on, so there is nothing to end.
        return false;
    }
}
