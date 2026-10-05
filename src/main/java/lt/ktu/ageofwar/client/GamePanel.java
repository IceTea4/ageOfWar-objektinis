package lt.ktu.ageofwar.client;

import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.MapDto;
import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.SoldierDto;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerDto;
import lt.ktu.ageofwar.common.TowerType;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.util.function.Consumer;

/** Draws whatever the latest server state says. Repaints ~60 times per second (R40). */
public class GamePanel extends JPanel {
    private static final Color BLUE = new Color(50, 90, 220);
    private static final Color RED = new Color(210, 50, 50);
    private static final Color GRASS = new Color(110, 170, 90);
    private static final Color ROAD = new Color(150, 140, 120);
    private static final int TOWER_SIZE = 30;

    private final ClientModel model;
    private final GameClient client;
    /** Tower type chosen in the shop and waiting for a click on the map, or null. */
    private TowerType placing;
    private Integer selectedTowerId;
    private PathPoint mouse;
    private Consumer<TowerDto> onTowerSelected = tower -> { };

    public GamePanel(ClientModel model, GameClient client) {
        this.model = model;
        this.client = client;
        setPreferredSize(new Dimension(1000, 600));
        setBackground(GRASS);
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                onClick(e);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mouse = toMap(e);
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
        new Timer(16, e -> repaint()).start();
    }

    public void startPlacing(TowerType type) {
        placing = type;
        selectTower(null);
    }

    public Integer getSelectedTowerId() {
        return selectedTowerId;
    }

    public void clearSelection() {
        selectTower(null);
    }

    /** Called with the newly selected own tower, or null when nothing is selected. */
    public void setOnTowerSelected(Consumer<TowerDto> listener) {
        onTowerSelected = listener;
    }

    private void onClick(MouseEvent e) {
        PathPoint at = toMap(e);
        if (at == null) {
            return;
        }
        if (SwingUtilities.isRightMouseButton(e)) {
            placing = null;
            selectTower(null);
        } else if (placing != null) {
            // Only a request - the tower appears once the server accepts it (R37).
            client.buildTower(placing, at.x, at.y);
            placing = null;
        } else {
            selectTower(ownTowerAt(at));
        }
    }

    private void selectTower(TowerDto tower) {
        selectedTowerId = tower == null ? null : tower.id;
        onTowerSelected.accept(tower);
    }

    private TowerDto ownTowerAt(PathPoint at) {
        GameStateDto state = model.state;
        if (state == null) {
            return null;
        }
        for (TowerDto t : state.towers) {
            if (t.team == model.myTeam && Math.abs(t.x - at.x) <= TOWER_SIZE / 2.0 && Math.abs(t.y - at.y) <= TOWER_SIZE / 2.0) {
                return t;
            }
        }
        return null;
    }

    private TowerDto findTower(GameStateDto state, Integer id) {
        if (state == null || id == null) {
            return null;
        }
        for (TowerDto t : state.towers) {
            if (t.id == id) {
                return t;
            }
        }
        return null;
    }

    private double scale(MapDto map) {
        return Math.min(getWidth() / (double) map.width, getHeight() / (double) map.height);
    }

    /** Screen pixel -> map coordinates (the map is scaled to fit the window). */
    private PathPoint toMap(MouseEvent e) {
        MapDto map = model.map;
        if (map == null) {
            return null;
        }
        double scale = scale(map);
        return new PathPoint(e.getX() / scale, e.getY() / scale);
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
        double scale = scale(map);
        g2.scale(scale, scale);
        drawRoad(g2, map);
        TowerDto selected = findTower(state, selectedTowerId);
        if (selectedTowerId != null && selected == null) {
            selectTower(null); // sold or game restarted
        }
        if (state != null) {
            drawCastle(g2, map.path.get(0), BLUE, state.blueCastleHp);
            drawCastle(g2, map.path.get(map.path.size() - 1), RED, state.redCastleHp);
            for (TowerDto tower : state.towers) {
                drawTower(g2, tower, tower == selected);
            }
            for (SoldierDto soldier : state.soldiers) {
                drawSoldier(g2, soldier);
            }
        }
        if (placing != null && mouse != null) {
            drawRange(g2, mouse.x, mouse.y, placing.range);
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

    private void drawTower(Graphics2D g2, TowerDto t, boolean selected) {
        int x = (int) t.x - TOWER_SIZE / 2;
        int y = (int) t.y - TOWER_SIZE / 2;
        if (selected) {
            drawRange(g2, t.x, t.y, t.type.range);
        }
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(x, y, TOWER_SIZE, TOWER_SIZE);
        g2.setColor(t.team == Team.BLUE ? BLUE : RED);
        g2.fillRect(x + 4, y + 4, TOWER_SIZE - 8, TOWER_SIZE - 8);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g2.drawString(t.type.name().substring(0, 1), x + 11, y + 20);
        g2.setColor(Color.BLACK);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        String label = t.targeting.name();
        g2.drawString(label, (int) t.x - g2.getFontMetrics().stringWidth(label) / 2, y + TOWER_SIZE + 11);
    }

    private void drawRange(Graphics2D g2, double cx, double cy, double range) {
        int r = (int) range;
        g2.setColor(new Color(255, 255, 255, 60));
        g2.fillOval((int) cx - r, (int) cy - r, r * 2, r * 2);
        g2.setColor(Color.WHITE);
        g2.drawOval((int) cx - r, (int) cy - r, r * 2, r * 2);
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
        if (placing != null) {
            g2.drawString("Place " + placing + " tower next to the road on your half (right click cancels)", 10, 80);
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
