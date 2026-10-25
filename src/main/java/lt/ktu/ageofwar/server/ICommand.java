package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.Team;

/** Command abstraction for requests received by the game server. */
public interface ICommand {
    boolean execute(Game game, Team team);

    default boolean isUndoable() {
        return false;
    }

    default boolean undo(Game game, Team team) {
        return false;
    }

    static ICommand from(ClientCommand command) {
        if (command == null || command.type == null) {
            return null;
        }

        return switch (command.type) {
            case ClientCommand.BUY_SOLDIER -> new BuySoldierCommand(command.soldierType);
            case ClientCommand.BUILD_TOWER -> new BuildTowerCommand(command.towerType, command.x, command.y);
            case ClientCommand.COPY_TOWER -> new CopyTowerCommand(command.towerId, command.x, command.y);
            case ClientCommand.SELL_TOWER -> new SellTowerCommand(command.towerId);
            case ClientCommand.SET_TARGETING -> new SetTargetingCommand(command.towerId, command.targeting);
            default -> null;
        };
    }
}
