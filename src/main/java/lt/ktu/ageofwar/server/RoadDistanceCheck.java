package lt.ktu.ageofwar.server;

/** Chain of Responsibility - ConcreteHandler: the tower must stand next to the road - not on it and not too far (R21). */
public class RoadDistanceCheck extends PlacementCheck {
    @Override
    public boolean check(PlacementRequest request) {
        double distance = request.path().project(request.x(), request.y()).distanceFromRoad();
        if (distance < Game.MIN_TOWER_ROAD_DISTANCE) {
            return reject(request, "too close to the road");
        }
        if (distance > Game.MAX_TOWER_ROAD_DISTANCE) {
            return reject(request, "too far from the road");
        }
        return checkNext(request);
    }
}
