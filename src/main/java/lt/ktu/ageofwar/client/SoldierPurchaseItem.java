package lt.ktu.ageofwar.client;

/** Composite component shared by individual soldier purchases and nested bundles. */
public interface SoldierPurchaseItem {
    String getName();
    int getCost();
    int getSoldierCount();
    void buy(GameClient client, Runnable onComplete);
}
