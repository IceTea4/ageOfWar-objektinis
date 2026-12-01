package lt.ktu.ageofwar.server;

/**
 * Administrative client of the game facade.
 * It keeps server lifecycle actions separate from the WebSocket transport client.
 */
public class GameAdminClient {
    private final GameFacade game;

    public GameAdminClient(GameFacade game) {
        this.game = game;
    }

    public void resetGame() {
        game.reset();
    }

    public void startGame() {
        game.start();
    }

    public void playerJoined() {
        game.playerJoined();
    }

    /** @return true if a match that was going on has been ended */
    public boolean abortGame() {
        return game.abort();
    }
}
