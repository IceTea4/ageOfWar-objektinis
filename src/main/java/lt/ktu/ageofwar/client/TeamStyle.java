package lt.ktu.ageofwar.client;

import java.awt.Color;
import java.awt.Graphics2D;

public interface TeamStyle {
    Color getColor();

    Color getOutlineColor();

    void drawTeamSymbol(Graphics2D graphics, int positionX, int positionY, int size);
}
