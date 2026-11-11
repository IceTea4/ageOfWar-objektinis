package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

/** Product of {@link SoldierFactory}. Concrete kinds: {@link Infantry}, {@link Archer}, {@link Knight}. */
public abstract class Soldier implements MapObject {
    private final int id;
    private final Team team;
    private final SoldierType type;
    private int hp;
    /** Distance walked from the soldier's own castle along the road. */
    private double progress;
    private double attackTimer;
    /** Map position, recalculated from {@link #progress} every tick (R29). */
    private double x;
    private double y;

    protected Soldier(int id, Team team, SoldierType type) {
        this.id = id;
        this.team = team;
        this.type = type;
        this.hp = type.hp;
    }

    public int getId() {
        return id;
    }

    public Team getTeam() {
        return team;
    }

    public SoldierType getType() {
        return type;
    }

    public int getHp() {
        return hp;
    }

    public int getDamage() {
        return type.damage;
    }

    public double getSpeed() {
        return type.speed;
    }

    public double getProgress() {
        return progress;
    }

    public void setProgress(double progress) {
        this.progress = progress;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** True if this soldier walks in front of {@code other} (both on the same team). */
    public boolean isAheadOf(Soldier other) {
        return getProgress() > other.getProgress()
                || (getProgress() == other.getProgress() && getId() < other.getId());
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void takeDamage(int damage) {
        hp -= damage;
    }

    public void cooldown(double dt) {
        attackTimer = Math.max(0, attackTimer - dt);
    }

    /** Returns true (and restarts the cooldown) if the soldier may hit something this tick. */
    public boolean tryAttack() {
        if (attackTimer > 0) {
            return false;
        }
        attackTimer = type.attackCooldown;
        return true;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "#" + id + "(" + team + ", hp=" + hp + ")";
    }

    /** Visitor: every soldier kind (and every decorated soldier) is visited as a soldier. */
    @Override
    public void accept(GameObjectVisitor visitor) {
        visitor.visitSoldier(this);
    }
}
