package lt.ktu.ageofwar.client;

import java.awt.Color;
import java.awt.Graphics2D;

public class CastleView extends GameObjectView {
    public static final int WIDTH = 60;
    public static final int HEIGHT = 80;
    public static final int BASE_OFFSET = 20;
    private static final int SYMBOL_SIZE = 20;
    private static final int SYMBOL_BOTTOM_MARGIN = 10;

    public CastleView(TeamStyle teamStyle) {
        super(teamStyle);
    }

    @Override
    public void draw(Graphics2D graphics, double positionX, double positionY, String label) {
        int left = (int) positionX - WIDTH / 2;
        int top = (int) positionY - HEIGHT + BASE_OFFSET;
        graphics.setColor(Color.DARK_GRAY);
        graphics.fillRect(left, top, WIDTH, HEIGHT);
        graphics.setColor(teamStyle.getColor());
        graphics.fillRect(left, top, WIDTH, 12);
        graphics.setColor(teamStyle.getOutlineColor());
        graphics.drawRect(left, top, WIDTH - 1, HEIGHT - 1);
        teamStyle.drawTeamSymbol(graphics,
                left + (WIDTH - SYMBOL_SIZE) / 2,
                top + HEIGHT - SYMBOL_SIZE - SYMBOL_BOTTOM_MARGIN,
                SYMBOL_SIZE);
    }
}
