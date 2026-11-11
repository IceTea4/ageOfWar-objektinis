package lt.ktu.ageofwar.server;

/** Chain of Responsibility - ConcreteHandler: the position sent by the client must be a real number. */
public class CoordinatesCheck extends PlacementCheck {
    @Override
    public boolean check(PlacementRequest request) {
        if (!Double.isFinite(request.x()) || !Double.isFinite(request.y())) {
            return reject(request, "invalid position");
        }
        return checkNext(request);
    }
}
