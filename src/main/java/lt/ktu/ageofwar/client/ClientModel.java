package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.MapDto;
import lt.ktu.ageofwar.common.Team;

/**
 * What the client currently knows. Written by the network thread, read by the Swing thread,
 * hence volatile. The client never changes game state itself (R35).
 */
public class ClientModel {
    public volatile Team myTeam;
    public volatile MapDto map;
    public volatile GameStateDto state;
    public volatile String info;
}
