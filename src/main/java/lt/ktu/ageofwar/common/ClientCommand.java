package lt.ktu.ageofwar.common;

/** Every message sent from client to server. */
public class ClientCommand {
    public static final String BUY_SOLDIER = "BUY_SOLDIER";
    public static final String BUILD_TOWER = "BUILD_TOWER";
    public static final String SELL_TOWER = "SELL_TOWER";
    public static final String SET_TARGETING = "SET_TARGETING";
    public static final String COPY_TOWER = "COPY_TOWER";
    public static final String UNDO = "UNDO";

    public String type;
    public SoldierType soldierType;  // BUY_SOLDIER
    public TowerType towerType;      // BUILD_TOWER
    public double x;                 // BUILD_TOWER
    public double y;                 // BUILD_TOWER
    public int towerId;              // SELL_TOWER, SET_TARGETING
    public TargetingType targeting;  // SET_TARGETING

    public static ClientCommand buySoldier(SoldierType soldierType) {
        ClientCommand c = new ClientCommand();
        c.type = BUY_SOLDIER;
        c.soldierType = soldierType;
        return c;
    }

    public static ClientCommand buildTower(TowerType towerType, double x, double y) {
        ClientCommand c = new ClientCommand();
        c.type = BUILD_TOWER;
        c.towerType = towerType;
        c.x = x;
        c.y = y;
        return c;
    }

    public static ClientCommand sellTower(int towerId) {
        ClientCommand c = new ClientCommand();
        c.type = SELL_TOWER;
        c.towerId = towerId;
        return c;
    }

    public static ClientCommand copyTower(int towerId, double x, double y) {
        ClientCommand command = new ClientCommand();
        command.type = COPY_TOWER;
        command.towerId = towerId;
        command.x = x;
        command.y = y;
        return command;
    }

    public static ClientCommand setTargeting(int towerId, TargetingType targeting) {
        ClientCommand c = new ClientCommand();
        c.type = SET_TARGETING;
        c.towerId = towerId;
        c.targeting = targeting;
        return c;
    }

    public static ClientCommand undo() {
        ClientCommand c = new ClientCommand();
        c.type = UNDO;
        return c;
    }
}
