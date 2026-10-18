package lt.ktu.ageofwar.client;

import java.awt.Color;
import java.awt.Graphics2D;

public class RedTeamStyle implements TeamStyle {
    private static final Color COLOR = new Color(210, 50, 50);
    private static final Color OUTLINE_COLOR = new Color(110, 20, 20);

    @Override
    public Color getColor() {
        return COLOR;
    }

    @Override
    public Color getOutlineColor() {
        return OUTLINE_COLOR;
    }

    @Override
    public void drawTeamSymbol(Graphics2D graphics, int positionX, int positionY, int size) {
        graphics.setColor(Color.WHITE);
        graphics.fillOval(positionX, positionY, size, size);
    }
}
