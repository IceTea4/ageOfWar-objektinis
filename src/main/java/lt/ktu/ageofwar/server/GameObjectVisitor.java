package lt.ktu.ageofwar.server;

/**
 * Visitor - Visitor interface: one job done over every object on the map.
 * There is one visit method per kind of object, so a visitor can treat each kind differently.
 * Which method runs depends on both the visitor and the object (double dispatch):
 * the object's {@code accept} picks the method, the visitor decides what it does.
 * <p>
 * Concrete visitors: {@link SnapshotVisitor}, {@link SoldierCountVisitor}, {@link TeamSummaryVisitor}.
 */
public interface GameObjectVisitor {
    void visitSoldier(Soldier soldier);

    void visitArrowTower(ArrowTower tower);

    void visitCannonTower(CannonTower tower);

    void visitCastle(Castle castle);
}
