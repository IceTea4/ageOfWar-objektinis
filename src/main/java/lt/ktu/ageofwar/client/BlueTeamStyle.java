package lt.ktu.ageofwar.client;

import java.awt.Color;
import java.awt.Graphics2D;

public class BlueTeamStyle implements TeamStyle {
    private static final Color COLOR = new Color(50, 90, 220);
    private static final Color OUTLINE_COLOR = new Color(20, 40, 110);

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
        graphics.fillRect(positionX, positionY, size, size);
    }
}
