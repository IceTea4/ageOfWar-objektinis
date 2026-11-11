package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

/**
 * Command for selling a tower. For Undo it is the Memento pattern's Caretaker:
 * it keeps the sold tower's sealed {@link Tower.Memento} and hands it back to the game,
 * without being able to read or change anything inside it.
 */
public final class SellTowerCommand implements ICommand {
    private final int towerId;
    private Tower.Memento soldTower;

    public SellTowerCommand(int towerId) {
        this.towerId = towerId;
    }

    @Override
    public boolean execute(Game game, Team team) {
        soldTower = game.sellTowerForCommand(team, towerId);
        return soldTower != null;
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public boolean undo(Game game, Team team) {
        return game.undoSellTower(team, soldTower);
    }
}
