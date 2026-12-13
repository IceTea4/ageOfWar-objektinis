package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.TowerType;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class GameWindow extends JFrame {
    /** True while the combo box is changed by code, so that no command is sent back to the server. */
    private boolean updatingTargeting;

    public GameWindow(GameClient client, ClientModel model) {
        super("Age of War");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                client.close();
            }
        });

        GamePanel gamePanel = new GamePanel(model, client);

        JPanel soldierShop = new JPanel();
        soldierShop.add(new JLabel("Soldiers:"));
        List<JButton> soldierButtons = new ArrayList<>();
        for (SoldierPurchaseItem item : PurchaseCatalog.items()) {
            JButton button = new JButton(item.getName() + " (" + item.getCost() + "g)");
            button.setToolTipText(item.getSoldierCount() + " soldier(s), one purchase every 1 s");
            button.setFocusable(false);
            button.addActionListener(e -> {
                soldierButtons.forEach(b -> b.setEnabled(false));
                item.buy(client, () -> soldierButtons.forEach(b -> b.setEnabled(true)));
            });
            soldierButtons.add(button);
            soldierShop.add(button);
        }

        JPanel towerShop = new JPanel();
        towerShop.add(new JLabel("Towers:"));
        for (TowerType type : TowerType.values()) {
            JButton button = new JButton(type.name() + " (" + type.cost + "g)");
            button.setFocusable(false);
            button.addActionListener(e -> gamePanel.startPlacing(type));
            towerShop.add(button);
        }

        // R24, R25: controls for the tower selected on the map.
        towerShop.add(new JLabel("   Selected tower targets:"));
        JComboBox<TargetingType> targeting = new JComboBox<>(TargetingType.values());
        targeting.setFocusable(false);
        targeting.setEnabled(false);
        targeting.addActionListener(e -> {
            Integer towerId = gamePanel.getSelectedTowerId();
            if (!updatingTargeting && towerId != null) {
                client.setTargeting(towerId, (TargetingType) targeting.getSelectedItem());
            }
        });
        towerShop.add(targeting);

        JButton sell = new JButton("Sell (50%)");
        sell.setFocusable(false);
        sell.setEnabled(false);
        sell.addActionListener(e -> {
            Integer towerId = gamePanel.getSelectedTowerId();
            if (towerId != null) {
                client.sellTower(towerId);
                gamePanel.clearSelection();
            }
        });
        towerShop.add(sell);

        JButton copy = new JButton("Copy");
        copy.setFocusable(false);
        copy.setEnabled(false);
        copy.addActionListener(event -> gamePanel.startCopying());
        towerShop.add(copy);

        JButton undo = new JButton("Undo");
        undo.setFocusable(false);
        undo.addActionListener(e -> client.undo());
        towerShop.add(undo);

        gamePanel.setOnTowerSelected(tower -> {
            targeting.setEnabled(tower != null);
            sell.setEnabled(tower != null);
            copy.setEnabled(tower != null);
            if (tower != null) {
                updatingTargeting = true;
                targeting.setSelectedItem(tower.targeting);
                updatingTargeting = false;
            }
        });

        JPanel shop = new JPanel(new GridLayout(2, 1));
        shop.add(soldierShop);
        shop.add(towerShop);

        setLayout(new BorderLayout());
        add(gamePanel, BorderLayout.CENTER);
        add(shop, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }
}
