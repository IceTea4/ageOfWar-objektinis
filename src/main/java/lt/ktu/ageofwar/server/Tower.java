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

    /**
     * Memento - Originator: seals this tower's whole state into a {@link Memento}
     * (used before the tower is sold, so Undo can bring it back exactly as it was).
     */
    public Memento save() {
        return new Snapshot(id, team, type, position.x, position.y, targeting, reloadTimer);
    }

    /**
     * Memento - Originator: rebuilds a tower from a memento. Only {@code Tower} can see the memento
     * through its wide interface; the cast is always safe because {@link Memento} is sealed.
     */
    public static Tower restore(Memento memento) {
        WideMemento state = (WideMemento) memento;
        Tower tower = switch (state.type()) {
            case ARROW -> new ArrowTower(state.id(), state.team(), state.x(), state.y(), state.targeting());
            case CANNON -> new CannonTower(state.id(), state.team(), state.x(), state.y(), state.targeting());
        };
        tower.reloadTimer = state.reloadTimer();
        return tower;
    }

    /**
     * Memento - narrow interface: what a caretaker such as {@link SellTowerCommand} sees.
     * It has no methods, so a caretaker can only hold the memento and pass it back, never read
     * or change it. It is sealed: no class outside {@code Tower} can pretend to be a tower memento.
     */
    public sealed interface Memento permits WideMemento {
    }

    /**
     * Memento - wide interface: everything needed to restore a tower. It is private, so only
     * the originator ({@code Tower}) can use it.
     */
    private sealed interface WideMemento extends Memento permits Snapshot {
        int id();

        Team team();

        TowerType type();

        double x();

        double y();

        TargetingStrategy targeting();

        double reloadTimer();
    }

    /**
     * Memento: an unchangeable snapshot of one tower. Private, so no other class can create one.
     * The values are plain copies (not the tower's own {@link PathPoint}), so moving the live
     * tower later cannot change the snapshot.
     */
    private record Snapshot(int id, Team team, TowerType type, double x, double y,
                            TargetingStrategy targeting, double reloadTimer) implements WideMemento {
        /** Hides the contents, so not even a log line can reveal them. */
        @Override
        public String toString() {
            return "Tower.Memento(sealed)";
        }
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

    /**
     * Template method (R23): one shot, always in the same order. It is final so no tower
     * can change the order - a concrete tower only fills in {@link #hit} (abstract, must be
     * overridden) and may switch on the optional report step through the
     * {@link #reportsShots} hook (has a default, may be overridden).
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
        if (reportsShots()) {
            reportShot(damaged);
        }
        startReload();
        return damaged;
    }

    /** Step 1 (same for every tower): shoots once every 1 / fireRate seconds. */
    private boolean isReloaded() {
        return reloadTimer <= 0;
    }

    /** Step 2 (same for every tower): filters the enemies in range and lets the current strategy choose one. */
    public final Soldier chooseTarget(List<Soldier> soldiers) {
        return targeting.selectTarget(this, enemiesInRange(soldiers));
    }

    /** Step 3 - primitive operation (different for each tower): damages the target and returns every soldier that was damaged. */
    protected abstract List<Soldier> hit(Soldier target, List<Soldier> soldiers);

    /**
     * Hook: should this tower report each shot in the server log? Off by default;
     * a tower that wants the optional report step overrides it ({@link CannonTower} does).
     */
    protected boolean reportsShots() {
        return false;
    }

    /** Step 4 - optional, runs only when the {@link #reportsShots} hook says so. */
    private void reportShot(List<Soldier> damaged) {
        int killed = 0;
        for (Soldier s : damaged) {
            if (!s.isAlive()) {
                killed++;
            }
        }
        GameLogger.getInstance().log(team + " " + type + " tower #" + id + " hit " + damaged.size()
                + " soldier(s), killed " + killed);
    }

    /** Step 5 (same for every tower). */
    private void startReload() {
        reloadTimer = 1.0 / type.fireRate;
    }

    /** Living enemy soldiers this tower can reach. */
    private List<Soldier> enemiesInRange(List<Soldier> soldiers) {
        List<Soldier> inRange = new ArrayList<>();
        for (Soldier s : soldiers) {
            if (s.getTeam() != team && s.isAlive() && inRange(s)) {
                inRange.add(s);
            }
        }
        return inRange;
    }
}
