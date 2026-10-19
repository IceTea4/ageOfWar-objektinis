package lt.ktu.ageofwar.server;

/**
 * Abstract Factory: creates the family of objects that belong to one side of the map -
 * its player, castle and territory. {@link Game} only knows this type and the abstract
 * products, so a blue castle can never end up paired with the red territory.
 */
public abstract class TeamFactory {
    public abstract Player createPlayer(int startGold);

    public abstract Castle createCastle(int hp);

    public abstract Territory createTerritory();
}
