package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.TargetingType;

import java.util.List;

/** Shoots the enemy closest to the tower. */
public class NearestTargetStrategy implements TargetingStrategy {
    @Override
    public Soldier selectTarget(Tower tower, List<Soldier> enemiesInRange) {
        Soldier best = null;
        for (Soldier s : enemiesInRange) {
            if (best == null || tower.distanceTo(s) < tower.distanceTo(best)) {
                best = s;
            }
        }
        return best;
    }

    @Override
    public TargetingType getType() {
        return TargetingType.NEAREST;
    }
}
