package lt.ktu.ageofwar.server;

/** Decorator that increases the decorated soldier's movement speed. */
public class FastSoldier extends SoldierDecorator {
    private static final double SPEED_MULTIPLIER = 1.2;

    public FastSoldier(Soldier soldier) {
        super(soldier);
    }

    @Override
    public double getSpeed() {
        return soldier.getSpeed() * SPEED_MULTIPLIER;
    }
}
