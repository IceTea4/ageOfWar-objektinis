package lt.ktu.ageofwar.server;

/** Chain of Responsibility - ConcreteHandler: the player must have enough gold (R12, R13). */
public class GoldCheck extends PlacementCheck {
    @Override
    public boolean check(PlacementRequest request) {
        if (!request.player().canAfford(request.cost())) {
            return reject(request, "not enough gold (" + request.player().getGold() + "/" + (int) request.cost() + ")");
        }
        return checkNext(request);
    }
}
