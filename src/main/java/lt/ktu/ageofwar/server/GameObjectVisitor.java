package lt.ktu.ageofwar.server;

/**
 * Visitor - Visitor interface: one job done over every object on the map.
 * There is one {@code visit} method per kind of object, all with the same name and told apart
 * by the parameter type (overloading), so a visitor can treat each kind differently.
 * Which method runs depends on both the visitor and the object (double dispatch):
 * the object's {@code accept} calls {@code visitor.visit(this)}, where {@code this} has the
 * object's own class, so it picks the matching overload; the visitor decides what it does.
 * <p>
 * Concrete visitors: {@link SnapshotVisitor}, {@link SoldierCountVisitor}, {@link TeamSummaryVisitor}.
 */
public interface GameObjectVisitor {
    void visit(Soldier soldier);

    void visit(ArrowTower tower);

    void visit(CannonTower tower);

    void visit(Castle castle);
}
