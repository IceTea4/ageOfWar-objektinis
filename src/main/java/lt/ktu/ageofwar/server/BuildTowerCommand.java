package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

public final class BuildTowerCommand implements ICommand {
    private final TowerType towerType;
    private final double x;
    private final double y;
    private int createdTowerId = -1;

    public BuildTowerCommand(TowerType towerType, double x, double y) {
        this.towerType = towerType;
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean execute(Game game, Team team) {
        createdTowerId = game.buildTowerForCommand(team, towerType, x, y);
        return createdTowerId >= 0;
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public boolean undo(Game game, Team team) {
        return game.undoBuildTower(team, createdTowerId);
    }
}
