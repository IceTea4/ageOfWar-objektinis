package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.SoldierType;
import java.util.List;

/** Client-only shop definitions. Nothing about bundles is sent to the server. */
public final class PurchaseCatalog {
    private PurchaseCatalog() {
    }

    public static List<SoldierPurchaseItem> items() {
        SoldierPurchaseItem infantry = new SoldierPurchase(SoldierType.INFANTRY);
        SoldierPurchaseItem archer = new SoldierPurchase(SoldierType.ARCHER);
        SoldierPurchaseItem knight = new SoldierPurchase(SoldierType.KNIGHT);

        SoldierPurchaseItem assault = new PurchaseBundle("Assault pack");
        assault.add(infantry);
        assault.add(infantry);
        assault.add(archer);

        SoldierPurchaseItem reinforcement = new PurchaseBundle("Reinforcement pack");
        reinforcement.add(assault);
        reinforcement.add(knight);

        return List.of(infantry, archer, knight, assault, reinforcement);
    }
}
