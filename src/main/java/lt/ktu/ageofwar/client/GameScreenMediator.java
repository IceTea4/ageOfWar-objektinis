package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.TowerDto;
import lt.ktu.ageofwar.common.TowerType;

public class GameScreenMediator implements ClientMediator {
    private final GameClient client;
    private GamePanel map;
    private SoldierShopPanel soldierShop;
    private TowerControlPanel towerControls;

    public GameScreenMediator(GameClient client) {
        this.client = client;
    }

    public void register(GamePanel map, SoldierShopPanel soldierShop, TowerControlPanel towerControls) {
        this.map = map;
        this.soldierShop = soldierShop;
        this.towerControls = towerControls;
    }

    @Override
    public void soldierPurchaseChosen(SoldierPurchaseItem item) {
        soldierShop.setButtonsEnabled(false);
        item.buy(client, () -> soldierShop.setButtonsEnabled(true));
    }

    @Override
    public void towerTypeChosen(TowerType type) {
        map.startPlacing(type);
    }

    @Override
    public void towerSelected(TowerDto tower) {
        towerControls.showTower(tower);
    }

    @Override
    public void targetingChosen(TargetingType targeting) {
        Integer towerId = map.getSelectedTowerId();
        if (towerId != null) {
            client.setTargeting(towerId, targeting);
        }
    }

    @Override
    public void sellRequested() {
        Integer towerId = map.getSelectedTowerId();
        if (towerId != null) {
            client.sellTower(towerId);
            map.clearSelection();
        }
    }

    @Override
    public void copyRequested() {
        map.startCopying();
    }

    @Override
    public void undoRequested() {
        client.undo();
    }
}
