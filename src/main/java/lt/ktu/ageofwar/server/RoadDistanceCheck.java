package lt.ktu.ageofwar.server;

/** Chain of Responsibility - ConcreteHandler: the tower must stand next to the road - not on it and not too far (R21). */
public class RoadDistanceCheck extends PlacementCheck {
    @Override
    protected String findProblem(PlacementRequest request) {
        double distance = request.path().project(request.x(), request.y()).distanceFromRoad();
        if (distance < Game.MIN_TOWER_ROAD_DISTANCE) {
            return "too close to the road";
        }
        if (distance > Game.MAX_TOWER_ROAD_DISTANCE) {
            return "too far from the road";
        }
        return null;
    }
}
