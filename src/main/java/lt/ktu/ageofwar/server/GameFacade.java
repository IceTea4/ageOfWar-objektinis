package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;

//Simplifies access to game operations for the server transport layer.
//GameFacade -> Game. Kitos klases kreipiasi cia, ne game klase
public class GameFacade {
    private final GamePath pathSubsystem;
    private final TowerDirector towerSubsystem;
    private final Game game;
    // one shared access rule, applied to every command of every player
    private final CommandPolicy commandPolicy = new CommandPolicy();
    private final Map<Team, Deque<ICommand>> commandHistory = new EnumMap<>(Team.class);

    public GameFacade(GamePath path) {
        this.pathSubsystem = path;
        this.towerSubsystem = new TowerDirector();
        this.game = new Game(pathSubsystem, new SoldierFactory(), towerSubsystem);
        for (Team team : Team.values()) {
            commandHistory.put(team, new ArrayDeque<>());
        }
    }

    public GamePhase getPhase() {
        return game.getPhase();
    }

    public synchronized void reset() {
        game.reset();
        clearHistory();
        commandPolicy.reset();
    }

    public synchronized void start() {
        game.start();
        clearHistory();
    }

    public void playerJoined() {
        game.playerJoined();
    }

    public boolean abort() {
        return game.abort();
    }

    public void addListener(GameListener listener) {
        game.addListener(listener);
    }

    public synchronized void handleCommand(Team team, ClientCommand command) {
        if (command != null && ClientCommand.UNDO.equals(command.type)) {
            undo(team);
            return;
        }
        ICommand real = ICommand.from(command);
        if (real == null) {
            return;
        }
        // Proxy
        ICommand guarded = new CommandAccessProxy(real, commandPolicy);
        if (guarded.execute(game, team) && guarded.isUndoable()) {
            commandHistory.get(team).push(guarded);
        }
    }

    public int getAllowedCommandCount() {
        return commandPolicy.getAllowedCount();
    }

    public int getBlockedCommandCount() {
        return commandPolicy.getBlockedCount();
    }

    public synchronized boolean undo(Team team) {
        Deque<ICommand> history = commandHistory.get(team);
        if (history == null || history.isEmpty()) {
            return false;
        }
        ICommand command = history.peek();
        if (!command.undo(game, team)) {
            return false;
        }
        history.pop();
        return true;
    }

    public void tick(double deltaTime) {
        game.tick(deltaTime);
    }

    public GameStateDto snapshot() {
        return game.snapshot();
    }

    private void clearHistory() {
        for (Deque<ICommand> history : commandHistory.values()) {
            history.clear();
        }
    }
}
