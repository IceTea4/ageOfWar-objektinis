package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.ServerMessage;

public class GameMessageAdapter implements GameMessageCodec {
    private final GsonMessageSerializer serializer;

    public GameMessageAdapter(GsonMessageSerializer serializer) {
        this.serializer = serializer;
    }

    @Override
    public ClientCommand readCommand(String text) {
        return serializer.toCommand(serializer.parseJson(text));
    }

    @Override
    public String writeMessage(ServerMessage message) {
        return serializer.toJson(message);
    }
}
