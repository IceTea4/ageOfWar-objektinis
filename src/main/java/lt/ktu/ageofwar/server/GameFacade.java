package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

//Simplifies access to game operations for the server transport layer.
//GameFacade -> Game. Kitos klases kreipiasi cia, ne game klase
public class GameFacade {
    private final GamePath pathSubsystem;
    private final TowerDirector towerSubsystem;
    private final Game game;

    public GameFacade(GamePath path) {
        this.pathSubsystem = path;
        this.towerSubsystem = new TowerDirector();
        this.game = new Game(pathSubsystem, new SoldierFactory(), towerSubsystem);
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
        ICommand gameCommand = ICommand.from(command);
        if (gameCommand != null) {
            gameCommand.execute(game, team);
        }
    }

    public void tick(double deltaTime) {
        game.tick(deltaTime);
    }

    public GameStateDto snapshot() {
        return game.snapshot();
    }
}