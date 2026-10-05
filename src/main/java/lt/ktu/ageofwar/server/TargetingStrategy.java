package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.TargetingType;

import java.util.List;

/**
 * Strategy: how a {@link Tower} picks which enemy to shoot (R24). The tower only knows this
 * interface, so its targeting rule can be swapped while the game is running.
 */
public interface TargetingStrategy {
    /** @param enemiesInRange alive enemy soldiers already within the tower's range; may be empty */
    Soldier selectTarget(Tower tower, List<Soldier> enemiesInRange);

    TargetingType getType();
}
