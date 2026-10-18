package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

public class TowerDirector {
    public Tower construct(TowerBuilder builder, int id, Team team, double x, double y) {
        return builder.reset()
                .owner(id, team)
                .position(x, y)
                .weapon()
                .targeting()
                .build();
    }
}