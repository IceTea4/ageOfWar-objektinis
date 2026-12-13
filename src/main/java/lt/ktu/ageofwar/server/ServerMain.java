package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.MapDto;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.file.Path;
import java.util.Collections;

/**
 * Usage: ServerMain [port] [mapFile]   (defaults: 8887 maps/default.json)
 */
public class ServerMain {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8887;
        Path mapFile = Path.of(args.length > 1 ? args[1] : "maps/default.json");

        MapDto map = MapLoader.load(mapFile);
        GameServer server = new GameServer(port, map);
        server.setReuseAddr(true);
        server.start();

        System.out.println("Age of War server started on port " + port + " using map " + mapFile);
        System.out.println("Players on the same LAN can connect to:");
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!ni.isUp() || ni.isLoopback()) {
                continue;
            }
            for (InetAddress address : Collections.list(ni.getInetAddresses())) {
                if (address instanceof Inet4Address) {
                    System.out.println("  " + address.getHostAddress() + ":" + port);
                }
            }
        }
        System.out.println("  localhost:" + port + " (this computer)");

        new ServerConsole(server.getGame(), System.in, System.out).start();
        System.out.println("Type commands here, or help to see them.");
    }
}
