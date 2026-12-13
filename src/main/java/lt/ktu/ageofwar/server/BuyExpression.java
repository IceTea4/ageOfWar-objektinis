package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

public class BuyExpression implements ConsoleExpression {
    private final Team team;
    private final SoldierType type;

    public BuyExpression(Team team, SoldierType type) {
        this.team = team;
        this.type = type;
    }

    @Override
    public boolean interpret(ConsoleContext context) {
        boolean bought = context.execute(team, ClientCommand.buySoldier(type));
        context.print(team + (bought ? " bought " : " could not buy ") + type);
        return bought;
    }
}
