package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

public class ConsoleLogListener implements GameListener {
    @Override
    public void onCastleDamaged(Team team, int damage) {
        System.out.println(team + " castle took " + damage + " damage");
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
