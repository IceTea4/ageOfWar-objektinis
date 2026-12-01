package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;

/**
 * State - State interface: what the game does in one phase of a match.
 * {@link Game} (the context) keeps one current state and hands start/tick/abort to it.
 * The states themselves decide when to move on and call {@link Game#changeState}:
 * <pre>
 *   Waiting --start--> Countdown --3 s--> Running --castle destroyed--> Over --start--> Countdown
 *                          |                  |
 *                          +------abort-------+-------------------------> Over
 *   Over --player joined--> Waiting;  reset() from any state --> Waiting
 * </pre>
 */
public interface GameState {
    /** The phase sent to the clients. */
    GamePhase phase();

    /** Whether players may buy soldiers and build, sell, copy or retarget towers now. */
    boolean allowsPlayerActions();

    /** Both players are connected and a match should begin. */
    void start(Game game);

    /** Called by the server game loop {@link GameServer#TICKS_PER_SECOND} times per second. */
    void tick(Game game, double dt);

    /** A player connected to the server. */
    void playerJoined(Game game);

    /**
     * A player left.
     *
     * @return true if this ended a match that was going on, so the other player must be told
     */
    boolean abort(Game game);

    /** Whole seconds left before the match starts; only the countdown has any. */
    default int secondsUntilStart() {
        return 0;
    }
}
