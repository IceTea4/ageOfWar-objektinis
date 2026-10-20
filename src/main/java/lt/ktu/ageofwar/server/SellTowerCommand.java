package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

public final class SellTowerCommand implements ICommand {
    private final int towerId;

    public SellTowerCommand(int towerId) {
        this.towerId = towerId;
    }

    @Override
    public void execute(Game game, Team team) {
        game.sellTower(team, towerId);
    }
}
