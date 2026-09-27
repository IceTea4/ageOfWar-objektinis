package lt.ktu.ageofwar.common;

/**
 * Balance table for soldiers (R14-R16). Shared so the client can show names and prices.
 */
public enum SoldierType {
    //        cost  hp  damage  speed(px/s)  range(px)  goldValue  attackCooldown(s)
    INFANTRY(   5,  60,     8,      40,          25,         3,        1.0),
    ARCHER(     8,  40,     6,      35,         120,         5,        1.2),
    KNIGHT(    15, 150,    15,      60,          30,         9,        1.0);

    public final int cost;
    public final int hp;
    public final int damage;
    public final double speed;
    public final double range;
    public final int goldValue;
    public final double attackCooldown;

    SoldierType(int cost, int hp, int damage, double speed, double range, int goldValue, double attackCooldown) {
        this.cost = cost;
        this.hp = hp;
        this.damage = damage;
        this.speed = speed;
        this.range = range;
        this.goldValue = goldValue;
        this.attackCooldown = attackCooldown;
    }
}
