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
        if (command == null || command.type == null) {
            return;
        }
        switch (command.type) {
            case ClientCommand.BUY_SOLDIER -> game.buySoldier(team, command.soldierType);
            case ClientCommand.BUILD_TOWER -> game.buildTower(team, command.towerType, command.x, command.y);
            case ClientCommand.SELL_TOWER -> game.sellTower(team, command.towerId);
            case ClientCommand.SET_TARGETING -> game.setTargeting(team, command.towerId, command.targeting);
            case ClientCommand.COPY_TOWER -> game.copyTower(team, command.towerId, command.x, command.y);
            default -> {
                // R38: unknown commands are ignored
            }
        }
    }

    public void tick(double deltaTime) {
        game.tick(deltaTime);
    }

    public GameStateDto snapshot() {
        return game.snapshot();
    }
}
