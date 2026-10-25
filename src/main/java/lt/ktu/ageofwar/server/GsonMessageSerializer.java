package lt.ktu.ageofwar.server;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.Json;
import lt.ktu.ageofwar.common.ServerMessage;

public class GsonMessageSerializer {
    private final Gson gson = Json.GSON;

    public JsonObject parseJson(String text) {
        return gson.fromJson(text, JsonObject.class);
    }

    public ClientCommand toCommand(JsonObject json) {
        return gson.fromJson(json, ClientCommand.class);
    }

    public String toJson(ServerMessage message) {
        return gson.toJson(message);
    }
}
