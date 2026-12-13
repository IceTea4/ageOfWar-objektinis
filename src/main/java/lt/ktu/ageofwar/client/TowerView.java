package lt.ktu.ageofwar.client;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class TowerView extends GameObjectView {
    public static final int SIZE = 30;
    private static final Font LABEL_FONT = FontFactory.get(Font.SANS_SERIF, Font.BOLD, 12);

    public TowerView(TeamStyle teamStyle) {
        super(teamStyle);
    }

    @Override
    public void draw(Graphics2D graphics, double positionX, double positionY, String label) {
        int left = (int) positionX - SIZE / 2;
        int top = (int) positionY - SIZE / 2;
        graphics.setColor(teamStyle.getOutlineColor());
        graphics.fillRect(left, top, SIZE, SIZE);
        graphics.setColor(teamStyle.getColor());
        graphics.fillRect(left + 4, top + 4, SIZE - 8, SIZE - 8);
        graphics.setColor(Color.WHITE);
        graphics.setFont(LABEL_FONT);
        graphics.drawString(label, left + 11, top + 20);
    }
}
