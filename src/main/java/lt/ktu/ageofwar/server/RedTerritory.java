package lt.ktu.ageofwar.server;

/** Concrete product of {@link RedTeamFactory}. The second half of the road, next to the red castle. */
public class RedTerritory implements Territory {
    @Override
    public boolean contains(GamePath path, double roadProgress) {
        return path.length() - roadProgress <= path.length() / 2;
    }
}
