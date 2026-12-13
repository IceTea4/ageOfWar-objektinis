package lt.ktu.ageofwar.client;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;

/** Transparent Composite: implements the child-management operations from the component. */
public final class PurchaseBundle implements SoldierPurchaseItem {
    private final String name;
    private final List<SoldierPurchaseItem> children = new ArrayList<>();

    public PurchaseBundle(String name) {
        this.name = name;
    }

    @Override
    public void add(SoldierPurchaseItem child) {
        children.add(child);
    }

    @Override
    public void remove(SoldierPurchaseItem child) {
        children.remove(child);
    }

    @Override
    public SoldierPurchaseItem getChild(int index) {
        return children.get(index);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getCost() {
        int cost = 0;
        for (SoldierPurchaseItem child : children) {
            cost += child.getCost();
        }
        return cost;
    }

    @Override
    public int getSoldierCount() {
        int count = 0;
        for (SoldierPurchaseItem child : children) {
            count += child.getSoldierCount();
        }
        return count;
    }

    @Override
    public void buy(GameClient client, Runnable onComplete) {
        if (!client.isOpen() || !client.canAfford(getCost())) {
            onComplete.run();
            return;
        }
        var items = List.copyOf(children).iterator();
        Timer timer = new Timer(1000, null);
        timer.setRepeats(false);
        timer.addActionListener(event -> {
            if (!client.isOpen() || !items.hasNext()) {
                onComplete.run();
                return;
            }
            items.next().buy(client, () -> {
                if (items.hasNext()) {
                    timer.setInitialDelay(1000);
                    timer.restart();
                } else {
                    onComplete.run();
                }
            });
        });
        timer.setInitialDelay(0);
        timer.start();
    }
}
