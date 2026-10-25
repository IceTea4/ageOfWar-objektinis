package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.Team;

/** Concrete product of {@link RedTeamFactory}. Stands at the end of the road. */
public class RedCastle extends Castle {
    public RedCastle(int hp) {
        super(Team.RED, hp);
    }

    @Override
    public double roadDistance(GamePath path, double progress) {
        return path.length() - progress;
    }

    @Override
    public void writeTo(GameStateDto dto) {
        dto.redCastleHp = Math.max(0, getHp());
    }
}
