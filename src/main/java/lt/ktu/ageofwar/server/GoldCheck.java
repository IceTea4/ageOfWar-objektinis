package lt.ktu.ageofwar.server;

/** Chain of Responsibility - ConcreteHandler: the player must have enough gold (R12, R13). */
public class GoldCheck extends PlacementCheck {
    @Override
    protected String findProblem(PlacementRequest request) {
        if (!request.player().canAfford(request.cost())) {
            return "not enough gold (" + request.player().getGold() + "/" + (int) request.cost() + ")";
        }
        return null;
    }
}
