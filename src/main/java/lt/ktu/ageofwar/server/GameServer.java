package lt.ktu.ageofwar.server;

import com.google.gson.JsonSyntaxException;
import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.Json;
import lt.ktu.ageofwar.common.MapDto;
import lt.ktu.ageofwar.common.ServerMessage;
import lt.ktu.ageofwar.common.Team;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Accepts two players, forwards their commands to {@link Game} and broadcasts the state (R35-R37). */
public class GameServer extends WebSocketServer {
    public static final int TICKS_PER_SECOND = 20;

    private final MapDto map;
    private final Game game;
    private final Map<WebSocket, Team> players = new ConcurrentHashMap<>();
    private final ScheduledExecutorService loop = Executors.newSingleThreadScheduledExecutor();

    public GameServer(int port, MapDto map) {
        super(new InetSocketAddress(port));
        this.map = map;
        this.game = new Game(new GamePath(map.path));
        this.game.addListener(new ConsoleLogListener());
    }

    @Override
    public void onStart() {
        setConnectionLostTimeout(2); // detect dropped clients quickly (R4)
        loop.scheduleAtFixedRate(this::tick, 0, 1000 / TICKS_PER_SECOND, TimeUnit.MILLISECONDS);
    }

    @Override
    public synchronized void onOpen(WebSocket conn, ClientHandshake handshake) {
        if (players.size() >= 2) { // R1
            conn.send(Json.GSON.toJson(ServerMessage.info("Server is full - only 2 players allowed")));
            conn.close();
            return;
        }
        if (game.getPhase() == GamePhase.OVER) {
            game.reset();
        }
        Team team = players.containsValue(Team.BLUE) ? Team.RED : Team.BLUE;
        players.put(conn, team);
        conn.send(Json.GSON.toJson(ServerMessage.welcome(team, map)));
        System.out.println(team + " joined from " + conn.getRemoteSocketAddress());

        if (players.size() == 2) { // R3
            game.start();
            System.out.println("Both players connected - game started");
        }
    }

    @Override
    public synchronized void onClose(WebSocket conn, int code, String reason, boolean remote) {
        Team team = players.remove(conn);
        if (team == null) {
            return;
        }
        System.out.println(team + " left");
        if (game.getPhase() == GamePhase.RUNNING) { // R4
            game.abort();
            broadcast(Json.GSON.toJson(ServerMessage.info("Opponent disconnected - game over")), players.keySet());
        }
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        Team team = players.get(conn);
        if (team == null) {
            return;
        }
        try {
            ClientCommand command = Json.GSON.fromJson(message, ClientCommand.class);
            if (command != null && ClientCommand.BUY_SOLDIER.equals(command.type)) {
                game.buySoldier(team, command.soldierType);
            }
        } catch (JsonSyntaxException e) {
            // R38: malformed commands are ignored
        }
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        ex.printStackTrace();
    }

    private void tick() {
        try {
            game.tick(1.0 / TICKS_PER_SECOND);
            if (!players.isEmpty()) {
                broadcast(Json.GSON.toJson(ServerMessage.state(game.snapshot())), players.keySet());
            }
        } catch (Exception e) {
            // An uncaught exception would silently stop the scheduled loop.
            e.printStackTrace();
        }
    }

    @Override
    public void stop() throws InterruptedException {
        loop.shutdownNow();
        super.stop();
    }
}
