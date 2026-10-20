package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

public final class BuySoldierCommand implements ICommand {
    private final SoldierType soldierType;

    public BuySoldierCommand(SoldierType soldierType) {
        this.soldierType = soldierType;
    }

    @Override
    public void execute(Game game, Team team) {
        game.buySoldier(team, soldierType);
    }
}
