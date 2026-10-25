package lt.ktu.ageofwar.server;

/** Abstract Factory - ConcreteFactory for the team that starts at the end of the road. */
public class RedTeamFactory extends TeamFactory {
    @Override
    public Player createPlayer(int startGold) {
        return new RedPlayer(startGold);
    }

    @Override
    public Castle createCastle(int hp) {
        return new RedCastle(hp);
    }

    @Override
    public Territory createTerritory() {
        return new RedTerritory();
    }
}
