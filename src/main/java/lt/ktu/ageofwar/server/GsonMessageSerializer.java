package lt.ktu.ageofwar.server;

import com.google.gson.Gson;
import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.Json;
import lt.ktu.ageofwar.common.ServerMessage;

public class GsonMessageSerializer {
    private final Gson gson = Json.GSON;

    public ClientCommand toCommand(String text) {
        return gson.fromJson(text, ClientCommand.class);
    }

    public String toJson(ServerMessage message) {
        return gson.toJson(message);
    }
}
