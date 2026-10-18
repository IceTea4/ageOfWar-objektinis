package lt.ktu.ageofwar.server;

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
}