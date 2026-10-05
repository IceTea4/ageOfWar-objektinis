package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

public class ConsoleLogListener implements GameListener {
    @Override
    public void onCastleDamaged(Team team, int newHp) {
        GameLogger.getInstance().log(team + " castle HP: " + newHp);
    }

    @Override
    public void onSoldierKilled(Team killerTeam, SoldierType dyingSoldierType) {
        GameLogger.getInstance().log(killerTeam + " killed a " + dyingSoldierType);
    }

    @Override
    public void onGameOver(String winner) {
        GameLogger.getInstance().log("Game over! Winner: " + winner);
    }
}
