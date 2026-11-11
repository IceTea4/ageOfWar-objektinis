package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

/** Abstract Factory - AbstractProduct of {@link TeamFactory}. Concrete kinds: {@link BlueCastle}, {@link RedCastle}. */
public abstract class Castle implements MapObject {
    private final Team team;
    private int hp;

    protected Castle(Team team, int hp) {
        this.team = team;
        this.hp = hp;
    }

    /**
     * Converts the distance a soldier walked from this castle into a distance from the start
     * of the road, because each castle stands at a different end of it (R17).
     */
    public abstract double roadDistance(GamePath path, double progress);

    /** Writes the HP into the snapshot field that belongs to this castle's team. */
    public abstract void writeTo(GameStateDto dto);

    public Team getTeam() {
        return team;
    }

    public int getHp() {
        return hp;
    }

    public void takeDamage(int damage) {
        hp -= damage;
    }

    public boolean isDestroyed() {
        return hp <= 0;
    }

    @Override
    public void accept(GameObjectVisitor visitor) {
        visitor.visitCastle(this);
    }
}
