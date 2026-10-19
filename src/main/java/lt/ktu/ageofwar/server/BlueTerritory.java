package lt.ktu.ageofwar.server;

/** Concrete product of {@link BlueTeamFactory}. The first half of the road, next to the blue castle. */
public class BlueTerritory implements Territory {
    @Override
    public boolean contains(GamePath path, double roadProgress) {
        return roadProgress <= path.length() / 2;
    }
}
