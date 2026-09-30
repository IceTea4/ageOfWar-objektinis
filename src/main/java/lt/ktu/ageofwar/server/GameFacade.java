package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

//Simplifies access to game operations for the server transport layer.
//GameFacade -> Game. Kitos klases kreipiasi cia, ne game klase
public class GameFacade {
    private final Game game;

    public GameFacade(GamePath path) {
        this.game = new Game(path);
    }

    public GamePhase getPhase() {
        return game.getPhase();
    }

    public void reset() {
        game.reset();
    }

    public void start() {
        game.start();
    }

    public void abort() {
        game.abort();
    }

    public void addListener(GameListener listener) {
        game.addListener(listener);
    }

    public void handleCommand(Team team, ClientCommand command) {
        if (command != null && ClientCommand.BUY_SOLDIER.equals(command.type)) {
            game.buySoldier(team, command.soldierType);
        }
    }

    public void tick(double deltaTime) {
        game.tick(deltaTime);
    }

    public GameStateDto snapshot() {
        return game.snapshot();
    }
}