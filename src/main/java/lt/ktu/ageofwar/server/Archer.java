package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

/** Concrete product of {@link SoldierFactory}. Fragile soldier that hits from a long range. */
public class Archer extends Soldier {
    public Archer(int id, Team team) {
        super(id, team, SoldierType.ARCHER);
    }
}
