package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

/** Concrete product of {@link SoldierFactory}. Cheap, short-range melee soldier. */
public class Infantry extends Soldier {
    public Infantry(int id, Team team) {
        super(id, team, SoldierType.INFANTRY);
    }
}
