package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

public class ConsoleLogListener implements GameListener {
    @Override
    public void onCastleDamaged(Team team, int newHp) {
        System.out.println(team + " castle HP: " + newHp);
    }

    @Override
    public void onSoldierKilled(Team killerTeam, SoldierType dyingSoldierType) {
        System.out.println(killerTeam + " killed a " + dyingSoldierType);
    }

    @Override
    public void onGameOver(String winner) {
        System.out.println("Game over! Winner: " + winner);
    }
}
