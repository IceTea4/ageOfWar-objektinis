package lt.ktu.ageofwar.client;

import java.awt.Graphics2D;

public abstract class GameObjectView {
    protected final TeamStyle teamStyle;

    protected GameObjectView(TeamStyle teamStyle) {
        this.teamStyle = teamStyle;
    }

    public abstract void draw(Graphics2D graphics, double positionX, double positionY, String label);
}
