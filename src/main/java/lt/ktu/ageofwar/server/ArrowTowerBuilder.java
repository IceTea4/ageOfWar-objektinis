package lt.ktu.ageofwar.server;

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
}
