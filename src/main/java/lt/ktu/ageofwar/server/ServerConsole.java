package lt.ktu.ageofwar.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class ServerConsole implements Runnable {
    private final ConsoleParser parser = new ConsoleParser();
    private final ConsoleContext context;
    private final BufferedReader input;

    public ServerConsole(GameFacade game, InputStream in, PrintStream out) {
        this.context = new ConsoleContext(game, out);
        this.input = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    public void start() {
        Thread thread = new Thread(this, "console");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = input.readLine()) != null) {
                handle(line.trim());
            }
        } catch (IOException e) {
            context.print("Console stopped: " + e.getMessage());
        }
    }

    public void handle(String line) {
        if (line.isEmpty()) {
            return;
        }
        if (line.equalsIgnoreCase("help")) {
            printHelp();
            return;
        }
        try {
            ConsoleExpression expression = parser.parse(line);
            context.print(expression.interpret(context) ? "OK" : "FAILED");
        } catch (IllegalArgumentException e) {
            context.print("Syntax error: " + e.getMessage() + " (type help)");
        }
    }

    private void printHelp() {
        context.print("Commands:");
        context.print("  buy <team> <soldier>             buy BLUE KNIGHT");
        context.print("  build <team> <tower> <x> <y>     build RED CANNON 850 160");
        context.print("Conditions: gold | castle | soldiers | towers <team> <|>|= <number>");
        context.print("Combine:    <a> and <b>   <a> or <b>   if <condition> then <a>");
        context.print("Examples:   buy RED INFANTRY and buy RED INFANTRY");
        context.print("            buy BLUE KNIGHT or buy BLUE INFANTRY");
        context.print("            if gold BLUE > 20 and towers BLUE < 3 then build BLUE ARROW 160 440");
    }
}
