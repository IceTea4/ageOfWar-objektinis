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
 *   reset() from any state --> Waiting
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

    /** A player left. */
    void abort(Game game);

    /** Whole seconds left before the match starts; only the countdown has any. */
    default int secondsUntilStart() {
        return 0;
    }
}
