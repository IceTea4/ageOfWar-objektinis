package lt.ktu.ageofwar.common;

/** Every message sent from server to client. Only the fields relevant to {@link #type} are set. */
public class ServerMessage {
    public static final String WELCOME = "WELCOME";
    public static final String STATE = "STATE";
    public static final String INFO = "INFO";

    public String type;
    public Team yourTeam;       // WELCOME
    public MapDto map;          // WELCOME
    public GameStateDto state;  // STATE
    public String text;         // INFO

    public static ServerMessage welcome(Team team, MapDto map) {
        ServerMessage m = new ServerMessage();
        m.type = WELCOME;
        m.yourTeam = team;
        m.map = map;
        return m;
    }

    public static ServerMessage state(GameStateDto state) {
        ServerMessage m = new ServerMessage();
        m.type = STATE;
        m.state = state;
        return m;
    }

    public static ServerMessage info(String text) {
        ServerMessage m = new ServerMessage();
        m.type = INFO;
        m.text = text;
        return m;
    }
}
