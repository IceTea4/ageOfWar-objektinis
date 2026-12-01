package lt.ktu.ageofwar.server;

/** Chain of Responsibility - ConcreteHandler: the tower must not overlap another tower. */
public class TowerOverlapCheck extends PlacementCheck {
    @Override
    protected String findProblem(PlacementRequest request) {
        for (Tower other : request.towers()) {
            if (Math.abs(other.getX() - request.x()) < 2 * Tower.RADIUS
                    && Math.abs(other.getY() - request.y()) < 2 * Tower.RADIUS) {
                return "overlaps tower #" + other.getId();
            }
        }
        return null;
    }
}
