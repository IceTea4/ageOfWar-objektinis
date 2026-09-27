package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.PathPoint;

import java.util.List;

/** The fixed road between the castles (R6, R7). Converts "distance along the road" into (x, y). */
public class GamePath {
    private final List<PathPoint> points;
    private final double[] cumulative;
    private final double length;

    public GamePath(List<PathPoint> points) {
        if (points == null || points.size() < 2) {
            throw new IllegalArgumentException("Path needs at least 2 points");
        }
        this.points = List.copyOf(points);
        this.cumulative = new double[points.size()];
        double total = 0;
        for (int i = 1; i < points.size(); i++) {
            total += distance(points.get(i - 1), points.get(i));
            cumulative[i] = total;
        }
        this.length = total;
    }

    public double length() {
        return length;
    }

    public PathPoint pointAt(double distance) {
        double d = Math.max(0, Math.min(length, distance));
        for (int i = 1; i < points.size(); i++) {
            if (d <= cumulative[i]) {
                PathPoint a = points.get(i - 1);
                PathPoint b = points.get(i);
                double segment = cumulative[i] - cumulative[i - 1];
                double t = segment == 0 ? 0 : (d - cumulative[i - 1]) / segment;
                return new PathPoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t);
            }
        }
        return points.get(points.size() - 1);
    }

    private static double distance(PathPoint a, PathPoint b) {
        return Math.hypot(b.x - a.x, b.y - a.y);
    }
}
