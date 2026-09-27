package lt.ktu.ageofwar.common;

/** Every message sent from client to server. */
public class ClientCommand {
    public static final String BUY_SOLDIER = "BUY_SOLDIER";

    public String type;
    public SoldierType soldierType;  // BUY_SOLDIER

    public static ClientCommand buySoldier(SoldierType soldierType) {
        ClientCommand c = new ClientCommand();
        c.type = BUY_SOLDIER;
        c.soldierType = soldierType;
        return c;
    }
}
