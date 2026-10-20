package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

public final class BuildTowerCommand implements ICommand {
    private final TowerType towerType;
    private final double x;
    private final double y;

    public BuildTowerCommand(TowerType towerType, double x, double y) {
        this.towerType = towerType;
        this.x = x;
        this.y = y;
    }

    @Override
    public void execute(Game game, Team team) {
        game.buildTower(team, towerType, x, y);
    }
}
