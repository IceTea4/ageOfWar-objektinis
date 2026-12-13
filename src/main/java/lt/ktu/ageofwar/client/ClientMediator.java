package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.TowerDto;
import lt.ktu.ageofwar.common.TowerType;

public interface ClientMediator {
    void soldierPurchaseChosen(SoldierPurchaseItem item);

    void towerTypeChosen(TowerType type);

    void towerSelected(TowerDto tower);

    void targetingChosen(TargetingType targeting);

    void sellRequested();

    void copyRequested();

    void undoRequested();
}
