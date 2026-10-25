package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

/** Concrete product of {@link BlueTeamFactory}. */
public class BluePlayer extends Player {
    public BluePlayer(int startGold) {
        super(Team.BLUE, startGold);
    }

    @Override
    public void writeTo(GameStateDto dto) {
        dto.blueGold = getGold();
    }
}
