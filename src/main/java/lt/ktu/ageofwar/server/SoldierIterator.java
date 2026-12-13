package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

import java.util.List;
import java.util.NoSuchElementException;

public class SoldierIterator implements GameIterator<Soldier> {
    private final List<Soldier> soldiers;
    private final Team team;
    private final boolean onlyAlive;
    private int index;

    public SoldierIterator(List<Soldier> soldiers, Team team, boolean onlyAlive) {
        this.soldiers = soldiers;
        this.team = team;
        this.onlyAlive = onlyAlive;
    }

    @Override
    public boolean hasNext() {
        while(index < soldiers.size() && !matches(soldiers.get(index))) {
            index++;
        }
        return index < soldiers.size();
    }

    @Override
    public Soldier next() {
        if(!hasNext()) {
            throw new NoSuchElementException();
        }
        return soldiers.get(index++);
    }

    @Override
    public void reset() {
        index = 0;
    }

    private boolean matches(Soldier soldier) {
        return (team == null || soldier.getTeam() == team) && (!onlyAlive || soldier.isAlive());
    }
}
