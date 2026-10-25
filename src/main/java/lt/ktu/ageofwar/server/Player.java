package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

/** Abstract Factory - AbstractProduct of {@link TeamFactory}. Concrete kinds: {@link BluePlayer}, {@link RedPlayer}. */
public abstract class Player {
    private final Team team;
    private double gold;

    protected Player(Team team, int startGold) {
        this.team = team;
        this.gold = startGold;
    }

    /** Writes the gold into the snapshot field that belongs to this player's team. */
    public abstract void writeTo(GameStateDto dto);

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
