package lt.ktu.ageofwar.server;

/**
 * Abstract Factory - AbstractProduct of {@link TeamFactory}: the part of the map where a team
 * may build towers (R21). Concrete kinds: {@link BlueTerritory}, {@link RedTerritory}.
 */
public interface Territory {
    /** @param roadProgress distance from the start of the road to the point closest to the tower */
    boolean contains(GamePath path, double roadProgress);
}
