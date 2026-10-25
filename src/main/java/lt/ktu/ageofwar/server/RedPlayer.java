package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

/** Concrete product of {@link RedTeamFactory}. */
public class RedPlayer extends Player {
    public RedPlayer(int startGold) {
        super(Team.RED, startGold);
    }

    @Override
    public void writeTo(GameStateDto dto) {
        dto.redGold = getGold();
    }
}
