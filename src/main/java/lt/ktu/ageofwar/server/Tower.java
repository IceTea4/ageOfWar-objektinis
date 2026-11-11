package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.TowerType;

import java.util.ArrayList;
import java.util.List;

/**
 * Defensive tower next to the road (R21-R25).
 * <p>
 * Template Method - AbstractClass: {@link #fire(List)} fixes the order of one shot
 * (reloaded? -> choose target -> hit -> start reloading). Every tower follows it; the concrete
 * towers ({@link ArrowTower}, {@link CannonTower}) only decide how the {@link #hit} step works.
 * <p>
 * Strategy context: the "choose target" step delegates to a swappable {@link TargetingStrategy}.
 */
public abstract class Tower implements MapObject {
    /** Half of the tower's square side, used for placement and overlap checks. */
    public static final double RADIUS = 15;

    private final int id;
    private final Team team;
    private final TowerType type;
    private final PathPoint position;
    private TargetingStrategy targeting;
    private double reloadTimer;

    protected Tower(int id, Team team, TowerType type, PathPoint position, TargetingStrategy targeting) {
        this.id = id;
        this.team = team;
        this.type = type;
        this.position = position;
        this.targeting = targeting;
    }

    public int getId() {
        return id;
    }

    public Team getTeam() {
        return team;
    }

    public TowerType getType() {
        return type;
    }

    public double getX() {
        return position.x;
    }

    public double getY() {
        return position.y;
    }

    public void setPosition(double x, double y) {
        position.x = x;
        position.y = y;
    }

    /** Prototype: the copy shares this tower's position object. */
    public Tower shallowCopy(int newId) {
        return copyWith(newId, position);
    }

    /** Prototype: the copy gets its own position object. */
    public Tower deepCopy(int newId) {
        return copyWith(newId, new PathPoint(position.x, position.y));
    }

    /** Each concrete tower creates a copy of its own class. */
    protected abstract Tower copyWith(int newId, PathPoint position);

    public TargetingStrategy getTargeting() {
        return targeting;
    }

    /** Swaps the targeting rule at runtime (R24). */
    public void setTargeting(TargetingStrategy targeting) {
        this.targeting = targeting;
    }

    public double distanceTo(Soldier soldier) {
        return Math.hypot(soldier.getX() - position.x, soldier.getY() - position.y);
    }

    /** R29: Euclidean distance between tower and soldier is compared with the tower range. */
    public boolean inRange(Soldier soldier) {
        return distanceTo(soldier) <= type.range;
    }

    public void reload(double dt) {
        reloadTimer = Math.max(0, reloadTimer - dt);
    }

    /**
     * Template method (R23): one shot, always in the same order. It is final so no tower
     * can change the order - a concrete tower only fills in {@link #hit}.
     *
     * @return every soldier damaged by this shot (empty if the tower did not shoot)
     */
    public final List<Soldier> fire(List<Soldier> soldiers) {
        if (!isReloaded()) {
            return List.of();
        }
        Soldier target = chooseTarget(soldiers);
        if (target == null) {
            return List.of();
        }
        List<Soldier> damaged = hit(target, soldiers);
        startReload();
        return damaged;
    }

    /** Step 1 (same for every tower): shoots once every 1 / fireRate seconds. */
    private boolean isReloaded() {
        return reloadTimer <= 0;
    }

    /** Step 2 (same for every tower): filters the enemies in range and lets the current strategy choose one. */
    public Soldier chooseTarget(List<Soldier> soldiers) {
        return targeting.selectTarget(this, enemiesInRange(soldiers));
    }

    /** Step 3 (different for each tower): damages the target and returns every soldier that was damaged. */
    protected abstract List<Soldier> hit(Soldier target, List<Soldier> soldiers);

    /** Step 4 (same for every tower). */
    private void startReload() {
        reloadTimer = 1.0 / type.fireRate;
    }

    /** Living enemy soldiers this tower can reach. */
    protected List<Soldier> enemiesInRange(List<Soldier> soldiers) {
        List<Soldier> inRange = new ArrayList<>();
        for (Soldier s : soldiers) {
            if (s.getTeam() != team && s.isAlive() && inRange(s)) {
                inRange.add(s);
            }
        }
        return inRange;
    }
}
