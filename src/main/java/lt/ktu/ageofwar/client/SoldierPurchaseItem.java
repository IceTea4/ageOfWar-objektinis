package lt.ktu.ageofwar.client;

/** Transparent Composite: leaves and bundles expose the same operations. */
public interface SoldierPurchaseItem {
    String getName();
    int getCost();
    int getSoldierCount();
    void add(SoldierPurchaseItem child);
    void remove(SoldierPurchaseItem child);
    SoldierPurchaseItem getChild(int index);
    void buy(GameClient client, Runnable onComplete);
}
