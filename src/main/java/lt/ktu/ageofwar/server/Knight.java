package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

/** Concrete product of {@link SoldierFactory}. Expensive, fast soldier with a lot of HP. */
public class Knight extends Soldier {
    public Knight(int id, Team team) {
        super(id, team, SoldierType.KNIGHT);
    }
}
