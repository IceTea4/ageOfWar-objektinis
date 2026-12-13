package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.TowerType;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TowerShopPanel extends JPanel {
    public TowerShopPanel(ClientMediator mediator) {
        add(new JLabel("Towers:"));
        for (TowerType type : TowerType.values()) {
            JButton button = new JButton(type.name() + " (" + type.cost + "g)");
            button.setFocusable(false);
            button.addActionListener(e -> mediator.towerTypeChosen(type));
            add(button);
        }
    }
}
