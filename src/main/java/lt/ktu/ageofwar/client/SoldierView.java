package lt.ktu.ageofwar.client;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class SoldierView extends GameObjectView {
    public static final int RADIUS = 10;
    private static final Font LABEL_FONT = FontFactory.get(Font.SANS_SERIF, Font.BOLD, 12);

    public SoldierView(TeamStyle teamStyle) {
        super(teamStyle);
    }

    @Override
    public void draw(Graphics2D graphics, double positionX, double positionY, String label) {
        int centerX = (int) positionX;
        int centerY = (int) positionY;
        graphics.setColor(teamStyle.getColor());
        graphics.fillOval(centerX - RADIUS, centerY - RADIUS, RADIUS * 2, RADIUS * 2);
        graphics.setColor(teamStyle.getOutlineColor());
        graphics.drawOval(centerX - RADIUS, centerY - RADIUS, RADIUS * 2, RADIUS * 2);
        graphics.setColor(Color.WHITE);
        graphics.setFont(LABEL_FONT);
        graphics.drawString(label, centerX - 4, centerY + 5);
    }
}
