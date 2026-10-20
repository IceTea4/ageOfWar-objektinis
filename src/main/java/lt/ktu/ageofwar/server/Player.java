package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

public class Player {
    private final Team team;
    private double gold;

    public Player(Team team, int startGold) {
        this.team = team;
        this.gold = startGold;
    }

    public Team getTeam() {
        return team;
    }

    public int getGold() {
        return (int) gold;
    }

    public boolean canAfford(double cost) {
        return gold >= cost;
    }

    public void spend(double cost) {
        gold -= cost;
    }

    public void earn(double amount) {
        gold += amount;
    }
}
