package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

/**
 * Factory Method - Creator: declares the factory method that returns a {@link Soldier}.
 * {@link Game} only knows this abstract type; the concrete creator decides which class to instantiate.
 */
public abstract class SoldierCreator {
    public abstract Soldier createSoldier(SoldierType type, int id, Team team);
}
