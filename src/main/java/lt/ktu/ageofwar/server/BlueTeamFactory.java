package lt.ktu.ageofwar.server;

/** Abstract Factory - ConcreteFactory for the team that starts at the beginning of the road. */
public class BlueTeamFactory extends TeamFactory {
    @Override
    public Player createPlayer(int startGold) {
        return new BluePlayer(startGold);
    }

    @Override
    public Castle createCastle(int hp) {
        return new BlueCastle(hp);
    }

    @Override
    public Territory createTerritory() {
        return new BlueTerritory();
    }
}
