package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

public class Castle {
    private final Team team;
    private int hp;

    public Castle(Team team, int hp) {
        this.team = team;
        this.hp = hp;
    }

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
}
