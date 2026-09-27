package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

public class Soldier {
    private final int id;
    private final Team team;
    private final SoldierType type;
    private int hp;
    /** Distance walked from the soldier's own castle along the road. */
    private double progress;
    private double attackTimer;

    public Soldier(int id, Team team, SoldierType type) {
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

    public double getProgress() {
        return progress;
    }

    public void setProgress(double progress) {
        this.progress = progress;
    }

    /** True if this soldier walks in front of {@code other} (both on the same team). */
    public boolean isAheadOf(Soldier other) {
        return progress > other.progress || (progress == other.progress && id < other.id);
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
}
