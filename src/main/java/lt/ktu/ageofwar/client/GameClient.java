package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Json;
import lt.ktu.ageofwar.common.ServerMessage;
import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class GameClient extends WebSocketClient {
    private final ClientModel model;

    public GameClient(URI serverUri, ClientModel model) {
        super(serverUri);
        this.model = model;
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        System.out.println("Connected to " + getURI());
    }

    @Override
    public void onMessage(String json) {
        ServerMessage message = Json.GSON.fromJson(json, ServerMessage.class);
        switch (message.type) {
            case ServerMessage.WELCOME -> {
                model.myTeam = message.yourTeam;
                model.map = message.map;
            }
            case ServerMessage.STATE -> model.state = message.state;
            case ServerMessage.INFO -> model.info = message.text;
            default -> System.out.println("Unknown message: " + json);
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        if (model.info == null) {
            model.info = "Disconnected from server";
        }
    }

    @Override
    public void onError(Exception ex) {
        ex.printStackTrace();
    }

    /** Only asks the server; the soldier appears once the server's next state arrives (R37). */
    public void buySoldier(SoldierType type) {
        if (isOpen()) {
            send(Json.GSON.toJson(ClientCommand.buySoldier(type)));
        }
    }

    public boolean canAfford(int cost) {
        GameStateDto state = model.state;
        Team team = model.myTeam;
        if (state == null || team == null) {
            return false;
        }
        int gold = team == Team.BLUE ? state.blueGold : state.redGold;
        return gold >= cost;
    }

    /** (x, y) are map coordinates; the server decides whether the spot is allowed (R21). */
    public void buildTower(TowerType type, double x, double y) {
        if (isOpen()) {
            send(Json.GSON.toJson(ClientCommand.buildTower(type, x, y)));
        }
    }

    public void sellTower(int towerId) {
        if (isOpen()) {
            send(Json.GSON.toJson(ClientCommand.sellTower(towerId)));
        }
    }

    public void copyTower(int towerId, double x, double y) {
        if (isOpen()) {
            send(Json.GSON.toJson(ClientCommand.copyTower(towerId, x, y)));
        }
    }

    public void setTargeting(int towerId, TargetingType targeting) {
        if (isOpen()) {
            send(Json.GSON.toJson(ClientCommand.setTargeting(towerId, targeting)));
        }
    }

    public void undo() {
        if (isOpen()) {
            send(Json.GSON.toJson(ClientCommand.undo()));
        }
    }
}
