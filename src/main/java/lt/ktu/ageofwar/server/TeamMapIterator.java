package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

import java.util.Map;
import java.util.NoSuchElementException;

public class TeamMapIterator<V> implements GameIterator<V> {
    private final Map<Team, V> map;
    private final Team[] teams = Team.values();
    private int index;

    public TeamMapIterator(Map<Team, V> map) {
        this.map = map;
    }

    @Override
    public boolean hasNext() {
        while (index < teams.length && !map.containsKey(teams[index])) {
            index++;
        }
        return index < teams.length;
    }

    @Override
    public V next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return map.get(teams[index++]);
    }

    @Override
    public void reset() {
        index = 0;
    }
}