package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

import java.util.EnumMap;
import java.util.Map;

/** Observer: counts kills and castle hits during one game and logs the totals when it ends. */
public class StatsListener implements GameListener {
    private final Map<Team, Integer> kills = new EnumMap<>(Team.class);
    private final Map<Team, Integer> castleHitsTaken = new EnumMap<>(Team.class);

    public StatsListener() {
        clear();
    }

    /** Every game starts from zero, also after one that was aborted. */
    @Override
    public void onGameStarted() {
        clear();
    }

    @Override
    public void onSoldierKilled(Team killerTeam, SoldierType dyingSoldierType) {
        kills.put(killerTeam, kills.get(killerTeam) + 1);
    }

    @Override
    public void onCastleDamaged(Team team, int newHp) {
        castleHitsTaken.put(team, castleHitsTaken.get(team) + 1);
    }

    @Override
    public void onGameOver(String winner) {
        StringBuilder summary = new StringBuilder("Stats:");
        for (Team team : Team.values()) {
            summary.append(' ').append(team).append(" kills ").append(getKills(team))
                    .append(", castle hits taken ").append(getCastleHitsTaken(team)).append(';');
        }
        GameLogger.getInstance().log(summary.toString());
    }

    public int getKills(Team team) {
        return kills.get(team);
    }

    public int getCastleHitsTaken(Team team) {
        return castleHitsTaken.get(team);
    }

    private void clear() {
        for (Team team : Team.values()) {
            kills.put(team, 0);
            castleHitsTaken.put(team, 0);
        }
    }
}
