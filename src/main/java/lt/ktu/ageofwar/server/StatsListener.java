package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class StatsListener implements GameListener {
    private final Map<Team, Integer> kills = new EnumMap<>(Team.class);
    private final Map<Team, Integer> castleHitsTaken = new EnumMap<>(Team.class);

    public StatsListener() {
        for (Team team : Team.values()) {
            kills.put(team, 0);
            castleHitsTaken.put(team, 0);
        }
    }
    @Override
    public void onSoldierKilled(Team killerTeam, SoldierType dyingSoldierType) {
        kills.put(killerTeam, kills.get(killerTeam) + 1);
    }
    @Override
    public void onCastleDamaged(Team team, int newHp) {
        castleHitsTaken.put(team, castleHitsTaken.get(team) + 1);
    }
    public int getKills(Team team) {
        return kills.get(team);
    }
    public int getCastleHitsTaken(Team team) {
        return castleHitsTaken.get(team);
    }

}
