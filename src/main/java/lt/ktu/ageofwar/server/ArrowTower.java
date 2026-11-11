package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

import java.util.List;

/** Template Method - ConcreteClass: an arrow hits only the chosen target. */
public final class ArrowTower extends Tower {
    public ArrowTower(int id, Team team, double x, double y, TargetingStrategy targeting) {
        this(id, team, new PathPoint(x, y), targeting);
    }

    private ArrowTower(int id, Team team, PathPoint position, TargetingStrategy targeting) {
        super(id, team, TowerType.ARROW, position, targeting);
    }

    @Override
    protected List<Soldier> hit(Soldier target, List<Soldier> soldiers) {
        target.takeDamage(getType().damage);
        return List.of(target);
    }

    @Override
    protected Tower copyWith(int newId, PathPoint position) {
        return new ArrowTower(newId, getTeam(), position, getTargeting());
    }

    @Override
    public void accept(GameObjectVisitor visitor) {
        visitor.visitArrowTower(this);
    }
}
