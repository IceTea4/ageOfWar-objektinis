package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.SoldierType;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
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

        JPanel shop = new JPanel();
        for (SoldierType type : SoldierType.values()) {
            JButton button = new JButton(type.name() + " (" + type.cost + "g)");
            button.setFocusable(false);
            button.addActionListener(e -> client.buySoldier(type));
            shop.add(button);
        }

        setLayout(new BorderLayout());
        add(new GamePanel(model), BorderLayout.CENTER);
        add(shop, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }
}
