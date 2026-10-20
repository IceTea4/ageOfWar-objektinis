package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.Team;

public final class SetTargetingCommand implements ICommand {
    private final int towerId;
    private final TargetingType targeting;

    public SetTargetingCommand(int towerId, TargetingType targeting) {
        this.towerId = towerId;
        this.targeting = targeting;
    }

    @Override
    public void execute(Game game, Team team) {
        game.setTargeting(team, towerId, targeting);
    }
}
