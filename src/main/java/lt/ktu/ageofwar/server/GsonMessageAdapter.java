package lt.ktu.ageofwar.server;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.Json;
import lt.ktu.ageofwar.common.ServerMessage;

public class GsonMessageAdapter implements GameMessageCodec {
    private final Gson gson = Json.GSON;

    @Override
    public ClientCommand readCommand(String text) {
        try {
            return gson.fromJson(text, ClientCommand.class);
        } catch (JsonSyntaxException | NumberFormatException exception) {
            return null;
        }
    }

    @Override
    public String writeMessage(ServerMessage message) {
        return gson.toJson(message);
    }
}
