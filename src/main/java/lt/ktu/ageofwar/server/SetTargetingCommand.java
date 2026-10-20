package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.Team;

public final class SetTargetingCommand implements ICommand {
    private final int towerId;
    private final TargetingType targeting;
    private TargetingType previousTargeting;

    public SetTargetingCommand(int towerId, TargetingType targeting) {
        this.towerId = towerId;
        this.targeting = targeting;
    }

    @Override
    public boolean execute(Game game, Team team) {
        previousTargeting = game.getTargeting(team, towerId);
        if (previousTargeting == null) {
            return false;
        }
        return game.setTargeting(team, towerId, targeting);
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public boolean undo(Game game, Team team) {
        return previousTargeting != null && game.setTargeting(team, towerId, previousTargeting);
    }
}
