package lt.ktu.ageofwar.client;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.List;

public class SoldierShopPanel extends JPanel {
    private final List<JButton> buttons = new ArrayList<>();

    public SoldierShopPanel(ClientMediator mediator) {
        add(new JLabel("Soldiers:"));
        for (SoldierPurchaseItem item : PurchaseCatalog.items()) {
            JButton button = new JButton(item.getName() + " (" + item.getCost() + "g)");
            button.setToolTipText(item.getSoldierCount() + " soldier(s), one purchase every 1 s");
            button.setFocusable(false);
            button.addActionListener(e -> mediator.soldierPurchaseChosen(item));
            buttons.add(button);
            add(button);
        }
    }

    public void setButtonsEnabled(boolean enabled) {
        for (JButton button : buttons) {
            button.setEnabled(enabled);
        }
    }
}
