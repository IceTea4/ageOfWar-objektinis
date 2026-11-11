package lt.ktu.ageofwar.server;

/** Chain of Responsibility - ConcreteHandler: the tower must stand on the player's own half of the map (R22). */
public class TerritoryCheck extends PlacementCheck {
    @Override
    public boolean check(PlacementRequest request) {
        double roadProgress = request.path().project(request.x(), request.y()).progress();
        if (!request.territory().contains(request.path(), roadProgress)) {
            return reject(request, "not on your half of the map");
        }
        return checkNext(request);
    }
}
