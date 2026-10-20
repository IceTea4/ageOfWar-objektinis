package lt.ktu.ageofwar.server;

/**
 * Decorator that gives an existing soldier a shield which halves incoming
 * damage. The decorated soldier keeps its original type and identity.
 */
public class ShieldedSoldier extends SoldierDecorator {
    private static final double DAMAGE_MULTIPLIER = 0.5;

    public ShieldedSoldier(Soldier soldier) {
        super(soldier);
    }

    @Override
    public void takeDamage(int damage) {
        int reducedDamage = damage <= 0
                ? damage
                : Math.max(1, (int) Math.ceil(damage * DAMAGE_MULTIPLIER));
        soldier.takeDamage(reducedDamage);
    }
}
