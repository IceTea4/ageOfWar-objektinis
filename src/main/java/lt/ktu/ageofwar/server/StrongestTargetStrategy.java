package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.TargetingType;

import java.util.List;

/** Shoots the enemy with the most HP left, to wear down tanks such as knights. */
public class StrongestTargetStrategy implements TargetingStrategy {
    @Override
    public Soldier selectTarget(Tower tower, List<Soldier> enemiesInRange) {
        Soldier best = null;
        for (Soldier s : enemiesInRange) {
            if (best == null || s.getHp() > best.getHp()) {
                best = s;
            }
        }
        return best;
    }

    @Override
    public TargetingType getType() {
        return TargetingType.STRONGEST;
    }
}
