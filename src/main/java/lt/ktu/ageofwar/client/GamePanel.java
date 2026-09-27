package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.MapDto;
import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.SoldierDto;
import lt.ktu.ageofwar.common.Team;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/** Draws whatever the latest server state says. Repaints ~60 times per second (R40). */
public class GamePanel extends JPanel {
    private static final Color BLUE = new Color(50, 90, 220);
    private static final Color RED = new Color(210, 50, 50);
    private static final Color GRASS = new Color(110, 170, 90);
    private static final Color ROAD = new Color(150, 140, 120);

    private final ClientModel model;

    public GamePanel(ClientModel model) {
        this.model = model;
        setPreferredSize(new Dimension(1000, 600));
        setBackground(GRASS);
        new Timer(16, e -> repaint()).start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        MapDto map = model.map;
        GameStateDto state = model.state;
        if (map == null) {
            drawCenteredText(g2, "Connecting...");
            return;
        }

        // Scale the world (map coordinates) to fit the window.
        AffineTransform screen = g2.getTransform();
        double scale = Math.min(getWidth() / (double) map.width, getHeight() / (double) map.height);
        g2.scale(scale, scale);
        drawRoad(g2, map);
        if (state != null) {
            drawCastle(g2, map.path.get(0), BLUE, state.blueCastleHp);
            drawCastle(g2, map.path.get(map.path.size() - 1), RED, state.redCastleHp);
            for (SoldierDto soldier : state.soldiers) {
                drawSoldier(g2, soldier);
            }
        }
        g2.setTransform(screen);

        drawHud(g2, state);
    }

    private void drawRoad(Graphics2D g2, MapDto map) {
        Path2D road = new Path2D.Double();
        road.moveTo(map.path.get(0).x, map.path.get(0).y);
        for (PathPoint p : map.path) {
            road.lineTo(p.x, p.y);
        }
        g2.setColor(ROAD);
        g2.setStroke(new BasicStroke(34, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(road);
        g2.setStroke(new BasicStroke(1));
    }

    private void drawCastle(Graphics2D g2, PathPoint at, Color color, int hp) {
        int w = 60;
        int h = 80;
        int x = (int) at.x - w / 2;
        int y = (int) at.y - h + 20;
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(x, y, w, h);
        g2.setColor(color);
        g2.fillRect(x, y, w, 12);
        drawHpBar(g2, x, y - 10, w, hp / 1000.0);
    }

    private void drawSoldier(Graphics2D g2, SoldierDto s) {
        int r = 10;
        int x = (int) s.x;
        int y = (int) s.y;
        g2.setColor(s.team == Team.BLUE ? BLUE : RED);
        g2.fillOval(x - r, y - r, r * 2, r * 2);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g2.drawString(s.type.name().substring(0, 1), x - 4, y + 5);
        drawHpBar(g2, x - r, y - r - 6, r * 2, s.hp / (double) s.maxHp);
    }

    private void drawHpBar(Graphics2D g2, int x, int y, int width, double fraction) {
        g2.setColor(Color.BLACK);
        g2.fillRect(x, y, width, 4);
        g2.setColor(Color.GREEN);
        g2.fillRect(x, y, (int) (width * Math.max(0, Math.min(1, fraction))), 4);
    }

    private void drawHud(Graphics2D g2, GameStateDto state) {
        Team me = model.myTeam;
        g2.setColor(Color.BLACK);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        g2.drawString("You are " + me, 10, 20);
        if (state != null) {
            int gold = me == Team.BLUE ? state.blueGold : state.redGold;
            g2.drawString("Gold: " + gold, 10, 40);
            g2.drawString("Blue castle: " + state.blueCastleHp + "   Red castle: " + state.redCastleHp, 10, 60);
        }

        if (model.info != null) {
            drawCenteredText(g2, model.info);
        } else if (state == null || state.phase == GamePhase.WAITING) {
            drawCenteredText(g2, "Waiting for the second player...");
        } else if (state.phase == GamePhase.OVER) {
            String text = "DRAW".equals(state.winner) ? "Draw!"
                    : me != null && me.name().equals(state.winner) ? "You win!" : "You lose!";
            drawCenteredText(g2, text);
        }
    }

    private void drawCenteredText(Graphics2D g2, String text) {
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        int width = g2.getFontMetrics().stringWidth(text);
        int x = (getWidth() - width) / 2;
        int y = getHeight() / 2;
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(x - 20, y - 40, width + 40, 56);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);
    }
}
