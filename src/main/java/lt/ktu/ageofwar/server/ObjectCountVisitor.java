package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

/** Visitor: counts each kind of map object belonging to the selected team. */
public class ObjectCountVisitor implements GameObjectVisitor {
    private final Team team;
    private int soldierCount;
    private int arrowTowerCount;
    private int cannonTowerCount;
    private int castleCount;

    public ObjectCountVisitor(Team team) {
        this.team = team;
    }

    @Override
    public void visit(Soldier soldier) {
        if (soldier.getTeam() == team) {
            soldierCount++;
        }
    }

    @Override
    public void visit(ArrowTower tower) {
        if (tower.getTeam() == team) {
            arrowTowerCount++;
        }
    }

    @Override
    public void visit(CannonTower tower) {
        if (tower.getTeam() == team) {
            cannonTowerCount++;
        }
    }

    @Override
    public void visit(Castle castle) {
        if (castle.getTeam() == team) {
            castleCount++;
        }
    }

    public int getSoldierCount() {
        return soldierCount;
    }

    public int getArrowTowerCount() {
        return arrowTowerCount;
    }

    public int getCannonTowerCount() {
        return cannonTowerCount;
    }

    public int getCastleCount() {
        return castleCount;
    }
}
