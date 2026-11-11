package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

public class ArrowTowerBuilder extends TowerBuilder {
    @Override
    public TowerBuilder weapon() {
        type = TowerType.ARROW;
        return this;
    }

    @Override
    public TowerBuilder targeting() {
        targeting = new NearestTargetStrategy();
        return this;
    }

    @Override
    protected Tower createTower(int id, Team team, double x, double y, TargetingStrategy targeting) {
        return new ArrowTower(id, team, x, y, targeting);
    }
}
