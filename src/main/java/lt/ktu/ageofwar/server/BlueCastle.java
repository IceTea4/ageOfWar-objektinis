package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

/** Concrete product of {@link BlueTeamFactory}. Stands at the start of the road. */
public class BlueCastle extends Castle {
    public BlueCastle(int hp) {
        super(Team.BLUE, hp);
    }

    @Override
    public double roadDistance(GamePath path, double progress) {
        return progress;
    }

    @Override
    public void writeTo(GameStateDto dto) {
        dto.blueCastleHp = Math.max(0, getHp());
    }
}
