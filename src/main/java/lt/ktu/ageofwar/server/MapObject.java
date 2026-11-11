package lt.ktu.ageofwar.server;

/** Visitor - Element: anything on the map a {@link GameObjectVisitor} can visit. */
public interface MapObject {
    /** Calls the visitor method that matches this object's class. */
    void accept(GameObjectVisitor visitor);
}
