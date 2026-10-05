package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.TargetingType;

import java.util.List;

/** Shoots the enemy that walked furthest, i.e. the one closest to our castle. */
public class FirstTargetStrategy implements TargetingStrategy {
    @Override
    public Soldier selectTarget(Tower tower, List<Soldier> enemiesInRange) {
        Soldier best = null;
        for (Soldier s : enemiesInRange) {
            if (best == null || s.getProgress() > best.getProgress()) {
                best = s;
            }
        }
        return best;
    }

    @Override
    public TargetingType getType() {
        return TargetingType.FIRST;
    }
}
