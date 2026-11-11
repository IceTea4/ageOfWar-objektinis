package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

/** Visitor - ConcreteVisitor: counts one team's soldiers (R20: at most 100 per player). Ignores towers and castles. */
public class SoldierCountVisitor implements GameObjectVisitor {
    private final Team team;
    private int count;

    public SoldierCountVisitor(Team team) {
        this.team = team;
    }

    @Override
    public void visitSoldier(Soldier soldier) {
        if (soldier.getTeam() == team) {
            count++;
        }
    }

    @Override
    public void visitArrowTower(ArrowTower tower) {
        // Towers are not soldiers.
    }

    @Override
    public void visitCannonTower(CannonTower tower) {
        // Towers are not soldiers.
    }

    @Override
    public void visitCastle(Castle castle) {
        // Castles are not soldiers.
    }

    public int getCount() {
        return count;
    }
}
