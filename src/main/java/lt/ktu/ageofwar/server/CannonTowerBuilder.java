package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

public class CannonTowerBuilder extends TowerBuilder {
    @Override
    public TowerBuilder weapon() {
        type = TowerType.CANNON;
        return this;
    }

    @Override
    public TowerBuilder targeting() {
        targeting = new StrongestTargetStrategy();
        return this;
    }

    @Override
    protected Tower createTower(int id, Team team, double x, double y, TargetingStrategy targeting) {
        return new CannonTower(id, team, x, y, targeting);
    }
}
