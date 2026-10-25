package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

/**
 * Factory Method - ConcreteCreator: the only place that knows which concrete {@link Soldier}
 * class belongs to a {@link SoldierType}. {@link Game} never calls {@code new Infantry/Archer/Knight}
 * itself, so adding a new soldier kind only touches this class and the balance table.
 */
public class SoldierFactory extends SoldierCreator {
    @Override
    public Soldier createSoldier(SoldierType type, int id, Team team) {
        return switch (type) {
            case INFANTRY -> new Infantry(id, team);
            case ARCHER -> new Archer(id, team);
            case KNIGHT -> new FastSoldier(
                    new StrongSoldier(
                            new ShieldedSoldier(
                                    new Knight(id, team))));
        };
    }
}
