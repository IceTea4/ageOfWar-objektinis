package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.TowerDto;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TowerControlPanel extends JPanel {
    private final JComboBox<TargetingType> targeting = new JComboBox<>(TargetingType.values());
    private final JButton sell = new JButton("Sell (50%)");
    private final JButton copy = new JButton("Copy");
    private boolean showingTower;

    public TowerControlPanel(ClientMediator mediator) {
        add(new JLabel("   Selected tower targets:"));
        targeting.setFocusable(false);
        targeting.addActionListener(e -> {
            if (!showingTower) {
                mediator.targetingChosen((TargetingType) targeting.getSelectedItem());
            }
        });
        add(targeting);

        sell.setFocusable(false);
        sell.addActionListener(e -> mediator.sellRequested());
        add(sell);

        copy.setFocusable(false);
        copy.addActionListener(e -> mediator.copyRequested());
        add(copy);

        JButton undo = new JButton("Undo");
        undo.setFocusable(false);
        undo.addActionListener(e -> mediator.undoRequested());
        add(undo);

        showTower(null);
    }

    public void showTower(TowerDto tower) {
        boolean selected = tower != null;
        targeting.setEnabled(selected);
        sell.setEnabled(selected);
        copy.setEnabled(selected);
        if (selected) {
            showingTower = true;
            targeting.setSelectedItem(tower.targeting);
            showingTower = false;
        }
    }
}
