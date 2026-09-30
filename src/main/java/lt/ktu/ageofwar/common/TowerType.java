package lt.ktu.ageofwar.common;

/**
 * Balance table for towers (R22). Shared so the client can show names, prices and ranges.
 */
public enum TowerType {
    //      cost  damage  fireRate(shots/s)  range(px)
    ARROW(   20,     5,         2.0,           130),
    CANNON(  35,    20,         0.5,           100);

    public final int cost;
    public final int damage;
    public final double fireRate;
    public final double range;

    TowerType(int cost, int damage, double fireRate, double range) {
        this.cost = cost;
        this.damage = damage;
        this.fireRate = fireRate;
        this.range = range;
    }
}
