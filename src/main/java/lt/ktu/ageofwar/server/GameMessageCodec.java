package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.ServerMessage;

public interface GameMessageCodec {
    ClientCommand readCommand(String text);

    String writeMessage(ServerMessage message);
}
