package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.SoldierDto;
import lt.ktu.ageofwar.common.TowerDto;

/** Visitor - ConcreteVisitor: copies every object into the state sent to the players each tick. */
public class SnapshotVisitor implements GameObjectVisitor {
    private final GameStateDto dto;

    public SnapshotVisitor(GameStateDto dto) {
        this.dto = dto;
    }

    @Override
    public void visitSoldier(Soldier soldier) {
        SoldierDto sd = new SoldierDto();
        sd.id = soldier.getId();
        sd.team = soldier.getTeam();
        sd.type = soldier.getType();
        sd.x = soldier.getX();
        sd.y = soldier.getY();
        sd.hp = soldier.getHp();
        sd.maxHp = soldier.getType().hp;
        dto.soldiers.add(sd);
    }

    @Override
    public void visitArrowTower(ArrowTower tower) {
        addTower(tower);
    }

    @Override
    public void visitCannonTower(CannonTower tower) {
        addTower(tower);
    }

    @Override
    public void visitCastle(Castle castle) {
        castle.writeTo(dto);
    }

    /** Both tower kinds look the same to the client; the type field tells them apart. */
    private void addTower(Tower tower) {
        TowerDto td = new TowerDto();
        td.id = tower.getId();
        td.team = tower.getTeam();
        td.type = tower.getType();
        td.x = tower.getX();
        td.y = tower.getY();
        td.targeting = tower.getTargeting().getType();
        dto.towers.add(td);
    }
}
