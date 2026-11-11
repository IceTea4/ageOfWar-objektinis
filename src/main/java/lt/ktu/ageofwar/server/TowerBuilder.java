package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

/**
 * Builder: assembles a {@link Tower} part by part. The concrete builders
 * ({@link ArrowTowerBuilder}, {@link CannonTowerBuilder}) know HOW each part is made,
 * {@link TowerDirector} knows in WHAT ORDER the steps are called.
 */
public abstract class TowerBuilder {
    private Integer id;
    private Team team;
    private Double x;
    private Double y;
    protected TowerType type;
    protected TargetingStrategy targeting;
    public TowerBuilder reset() {
        id = null;
        team = null;
        x = null;
        y = null;
        type = null;
        targeting = null;
        return this;
    }

    public TowerBuilder owner(int id, Team team) {
        this.id = id;
        this.team = team;
        return this;
    }

    public TowerBuilder position(double x, double y) {
        this.x = x;
        this.y = y;
        return this;
    }

    public abstract TowerBuilder weapon();

    public abstract TowerBuilder targeting();

    public Tower build() {
        if (id == null || team == null || x == null || y == null) {
            throw new IllegalStateException("Tower needs an owner and a position");
        }
        if (type == null || targeting == null) {
            throw new IllegalStateException("Tower needs a weapon and targeting");
        }
        return createTower(id, team, x, y, targeting);
    }

    /** Each concrete builder creates its own kind of tower ({@link ArrowTower} or {@link CannonTower}). */
    protected abstract Tower createTower(int id, Team team, double x, double y, TargetingStrategy targeting);
}