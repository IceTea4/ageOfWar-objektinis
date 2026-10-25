package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

public final class CopyTowerCommand implements ICommand {
    private final int towerId;
    private final double x;
    private final double y;
    private int createdTowerId = -1;

    public CopyTowerCommand(int towerId, double x, double y) {
        this.towerId = towerId;
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean execute(Game game, Team team) {
        createdTowerId = game.copyTowerForCommand(team, towerId, x, y);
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
