package lt.ktu.ageofwar.server;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Concrete iterator over the towers' map (tower id -> tower), in the order the towers were placed.
 * It is a static iterator: it walks a copy taken when it was created, so a tower sold or built
 * during the walk cannot break it.
 */
public class TowerIterator implements GameIterator<Tower> {
    private final Tower[] towers;
    private int index;

    public TowerIterator(Map<Integer, Tower> towers) {
        this.towers = towers.values().toArray(new Tower[0]);
    }

    @Override
    public boolean hasNext() {
        return index < towers.length;
    }

    @Override
    public Tower next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return towers[index++];
    }

    @Override
    public void reset() {
        index = 0;
    }
}
