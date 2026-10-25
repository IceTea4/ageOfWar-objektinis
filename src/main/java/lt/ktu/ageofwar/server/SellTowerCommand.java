package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.TowerType;

public final class SellTowerCommand implements ICommand {
    private final int towerId;
    private TowerType soldTowerType;
    private double soldX;
    private double soldY;
    private TargetingType soldTargeting;

    public SellTowerCommand(int towerId) {
        this.towerId = towerId;
    }

    @Override
    public boolean execute(Game game, Team team) {
        Tower tower = game.findTowerForCommand(team, towerId);
        if (tower == null || !game.sellTower(team, towerId)) {
            return false;
        }
        soldTowerType = tower.getType();
        soldX = tower.getX();
        soldY = tower.getY();
        soldTargeting = tower.getTargeting().getType();
        return true;
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public boolean undo(Game game, Team team) {
        return game.undoSellTower(team, towerId, soldTowerType, soldX, soldY, soldTargeting);
    }
}
