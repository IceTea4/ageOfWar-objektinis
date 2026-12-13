package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

public class BuildExpression implements ConsoleExpression {
    private final Team team;
    private final TowerType type;
    private final double x;
    private final double y;

    public BuildExpression(Team team, TowerType type, double x, double y) {
        this.team = team;
        this.type = type;
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean interpret(ConsoleContext context) {
        boolean built = context.execute(team, ClientCommand.buildTower(type, x, y));
        context.print(team + (built ? " built " : " could not build ") + type + " tower at " + x + ", " + y);
        return built;
    }
}
