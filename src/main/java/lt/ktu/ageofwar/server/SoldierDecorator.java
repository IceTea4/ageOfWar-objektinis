package lt.ktu.ageofwar.server;

/**
 * Decorator base for adding behavior to an existing {@link Soldier} without
 * introducing another {@link lt.ktu.ageofwar.common.SoldierType}.
 */
public abstract class SoldierDecorator extends Soldier {
    protected final Soldier soldier;

    protected SoldierDecorator(Soldier soldier) {
        super(soldier.getId(), soldier.getTeam(), soldier.getType());
        this.soldier = soldier;
    }

    @Override
    public int getHp() {
        return soldier.getHp();
    }

    @Override
    public int getDamage() {
        return soldier.getDamage();
    }

    @Override
    public double getSpeed() {
        return soldier.getSpeed();
    }

    @Override
    public double getProgress() {
        return soldier.getProgress();
    }

    @Override
    public void setProgress(double progress) {
        soldier.setProgress(progress);
    }

    @Override
    public double getX() {
        return soldier.getX();
    }

    @Override
    public double getY() {
        return soldier.getY();
    }

    @Override
    public void setPosition(double x, double y) {
        soldier.setPosition(x, y);
    }

    @Override
    public boolean isAheadOf(Soldier other) {
        return soldier.isAheadOf(other);
    }

    @Override
    public boolean isAlive() {
        return soldier.isAlive();
    }

    @Override
    public void takeDamage(int damage) {
        soldier.takeDamage(damage);
    }

    @Override
    public void cooldown(double dt) {
        soldier.cooldown(dt);
    }

    @Override
    public boolean tryAttack() {
        return soldier.tryAttack();
    }
}
