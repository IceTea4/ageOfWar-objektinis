package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

import java.util.ArrayList;
import java.util.List;

/**
 * Template Method - ConcreteClass: a cannonball hits the chosen target with full damage
 * and every other enemy close to it with half damage (splash).
 */
public final class CannonTower extends Tower {
    /** Enemies within this many pixels of the target also get hit. */
    public static final double SPLASH_RADIUS = 40;
    public static final double SPLASH_DAMAGE_MULTIPLIER = 0.5;

    public CannonTower(int id, Team team, double x, double y, TargetingStrategy targeting) {
        this(id, team, new PathPoint(x, y), targeting);
    }

    private CannonTower(int id, Team team, PathPoint position, TargetingStrategy targeting) {
        super(id, team, TowerType.CANNON, position, targeting);
    }

    @Override
    protected List<Soldier> hit(Soldier target, List<Soldier> soldiers) {
        List<Soldier> damaged = new ArrayList<>();
        int splashDamage = (int) Math.ceil(getType().damage * SPLASH_DAMAGE_MULTIPLIER);
        for (Soldier s : soldiers) {
            if (s != target && s.getTeam() != getTeam() && s.isAlive()
                    && Math.hypot(s.getX() - target.getX(), s.getY() - target.getY()) <= SPLASH_RADIUS) {
                damaged.add(s);
            }
        }
        for (Soldier s : damaged) {
            s.takeDamage(splashDamage);
        }
        target.takeDamage(getType().damage);
        damaged.add(0, target);
        return damaged;
    }

    /** Hook override: a cannon shot can hit several soldiers, so it switches on the optional report step. */
    @Override
    protected boolean reportsShots() {
        return true;
    }

    @Override
    protected Tower copyWith(int newId, PathPoint position) {
        return new CannonTower(newId, getTeam(), position, getTargeting());
    }

    @Override
    public void accept(GameObjectVisitor visitor) {
        visitor.visitCannonTower(this);
    }
}
