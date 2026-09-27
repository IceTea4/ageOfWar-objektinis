package lt.ktu.ageofwar.client;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.net.URI;
import java.util.concurrent.TimeUnit;

/**
 * Usage: ClientMain [host:port]   (asks in a dialog if not given)
 */
public class ClientMain {
    public static void main(String[] args) throws Exception {
        String address = args.length > 0 ? args[0]
                : JOptionPane.showInputDialog(null, "Server address (host:port):", "localhost:8887");
        if (address == null || address.isBlank()) {
            return;
        }

        ClientModel model = new ClientModel();
        GameClient client = new GameClient(URI.create("ws://" + address.trim()), model);
        if (!client.connectBlocking(2, TimeUnit.SECONDS)) { // R2
            JOptionPane.showMessageDialog(null, "Could not connect to " + address,
                    "Age of War", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> new GameWindow(client, model).setVisible(true));
    }
}
