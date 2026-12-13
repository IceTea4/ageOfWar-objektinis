package lt.ktu.ageofwar.server;

public interface GameIterator<T> {
    boolean hasNext();
    T next();
    void reset();
}
