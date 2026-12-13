package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

import java.io.PrintStream;

public class ConsoleContext {
    private final GameFacade game;
    private final PrintStream out;

    public ConsoleContext(GameFacade game, PrintStream out) {
        this.game = game;
        this.out = out;
    }

    public boolean execute(Team team, ClientCommand command) {
        return game.handleConsoleCommand(team, command);
    }

    public GameStateDto state() {
        return game.snapshot();
    }

    public void print(String text) {
        out.println(text);
    }
}
