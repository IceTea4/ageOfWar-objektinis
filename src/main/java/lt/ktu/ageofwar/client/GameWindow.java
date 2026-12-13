package lt.ktu.ageofwar.client;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GameWindow extends JFrame {
    public GameWindow(GameClient client, ClientModel model) {
        super("Age of War");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                client.close();
            }
        });

        GameScreenMediator mediator = new GameScreenMediator(client);
        GamePanel gamePanel = new GamePanel(model, client, mediator);
        SoldierShopPanel soldierShop = new SoldierShopPanel(mediator);
        TowerShopPanel towerShop = new TowerShopPanel(mediator);
        TowerControlPanel towerControls = new TowerControlPanel(mediator);
        mediator.register(gamePanel, soldierShop, towerControls);

        JPanel towerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        towerRow.add(towerShop);
        towerRow.add(towerControls);

        JPanel shop = new JPanel(new GridLayout(2, 1));
        shop.add(soldierShop);
        shop.add(towerRow);

        setLayout(new BorderLayout());
        add(gamePanel, BorderLayout.CENTER);
        add(shop, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }
}
