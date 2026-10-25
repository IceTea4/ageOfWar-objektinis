package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.TowerType;

import java.util.ArrayList;
import java.util.List;

/** Defensive tower next to the road (R21-R25). Strategy context: delegates target choice to {@link TargetingStrategy}. */
public class Tower {
    /** Half of the tower's square side, used for placement and overlap checks. */
    public static final double RADIUS = 15;

    private final int id;
    private final Team team;
    private final TowerType type;
    private final PathPoint position;
    private TargetingStrategy targeting;
    private double reloadTimer;

    public Tower(int id, Team team, TowerType type, double x, double y, TargetingStrategy targeting) {
        this(id, team, type, new PathPoint(x, y), targeting);
    }

    private Tower(int id, Team team, TowerType type, PathPoint position, TargetingStrategy targeting) {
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

    public Tower shallowCopy(int newId) {
        return new Tower(newId, team, type, position, targeting);
    }

    public Tower deepCopy(int newId) {
        return new Tower(newId, team, type, new PathPoint(position.x, position.y), targeting);
    }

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

    /** Filters the enemies the tower can reach and lets the current strategy choose one. */
    public Soldier chooseTarget(List<Soldier> enemies) {
        List<Soldier> inRange = new ArrayList<>();
        for (Soldier s : enemies) {
            if (s.getTeam() != team && s.isAlive() && inRange(s)) {
                inRange.add(s);
            }
        }
        return targeting.selectTarget(this, inRange);
    }

    /** R23: shoots once every 1 / fireRate seconds. Returns the soldier that was hit, or null. */
    public Soldier fire(List<Soldier> enemies) {
        if (reloadTimer > 0) {
            return null;
        }
        Soldier target = chooseTarget(enemies);
        if (target == null) {
            return null;
        }
        target.takeDamage(type.damage);
        reloadTimer = 1.0 / type.fireRate;
        return target;
    }
}
