package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.SoldierType;

/** Composite leaf: sends the existing single-soldier command. */
public final class SoldierPurchase implements SoldierPurchaseItem {
    private final SoldierType type;

    public SoldierPurchase(SoldierType type) {
        this.type = type;
    }

    @Override
    public String getName() {
        return type.name();
    }

    @Override
    public int getCost() {
        return type.cost;
    }

    @Override
    public int getSoldierCount() {
        return 1;
    }

    @Override
    public void add(SoldierPurchaseItem child) {
        throw new UnsupportedOperationException("A single soldier purchase cannot have children");
    }

    @Override
    public void remove(SoldierPurchaseItem child) {
        throw new UnsupportedOperationException("A single soldier purchase cannot have children");
    }

    @Override
    public SoldierPurchaseItem getChild(int index) {
        throw new UnsupportedOperationException("A single soldier purchase cannot have children");
    }

    @Override
    public void buy(GameClient client, Runnable onComplete) {
        client.buySoldier(type);
        onComplete.run();
    }
}
