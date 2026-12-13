package lt.ktu.ageofwar.common;

import java.util.ArrayList;
import java.util.List;

/** Snapshot of the whole game, sent by the server every tick. */
public class GameStateDto {
    public GamePhase phase;
    /** Whole seconds left before the match starts (only during COUNTDOWN). */
    public int countdown;
    /** "BLUE", "RED", "DRAW" or null while the game is not decided. */
    public String winner;
    public int blueGold;
    public int redGold;
    public int blueCastleHp;
    public int redCastleHp;
    public int maxSoldiersPerPlayer;
    public ObjectCountsDto blueCounts;
    public ObjectCountsDto redCounts;
    public List<SoldierDto> soldiers = new ArrayList<>();
    public List<TowerDto> towers = new ArrayList<>();
}
