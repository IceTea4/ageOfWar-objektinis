package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;

/** Chain of Responsibility - ConcreteHandler: towers can only be placed while the game is running. */
public class GameRunningCheck extends PlacementCheck {
    @Override
    public boolean check(PlacementRequest request) {
        if (request.phase() != GamePhase.RUNNING) {
            return reject(request, "the game is not running");
        }
        return checkNext(request);
    }
}
