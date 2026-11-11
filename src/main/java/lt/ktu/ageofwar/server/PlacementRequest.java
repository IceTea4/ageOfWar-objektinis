package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.Team;

import java.util.List;

/**
 * Chain of Responsibility - the request passed along the {@link PlacementCheck} chain:
 * a player wants a tower worth {@code cost} gold at (x, y). It carries everything the
 * checks need, so no check has to reach back into {@link Game}.
 */
public record PlacementRequest(Team team, double x, double y, double cost,
                               GamePhase phase, Player player, Territory territory,
                               GamePath path, List<Tower> towers) {
}
