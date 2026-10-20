package lt.ktu.ageofwar.server;

/** Decorator that increases the decorated soldier's attack damage. */
public class StrongSoldier extends SoldierDecorator {
    private static final double DAMAGE_MULTIPLIER = 1.2;

    public StrongSoldier(Soldier soldier) {
        super(soldier);
    }

    @Override
    public int getDamage() {
        return (int) Math.ceil(soldier.getDamage() * DAMAGE_MULTIPLIER);
    }
}
