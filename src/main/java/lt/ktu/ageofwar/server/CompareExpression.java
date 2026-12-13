package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.SoldierDto;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerDto;

public class CompareExpression implements ConsoleExpression {
    private final String quantity;
    private final Team team;
    private final String operator;
    private final int number;

    public CompareExpression(String quantity, Team team, String operator, int number) {
        this.quantity = quantity;
        this.team = team;
        this.operator = operator;
        this.number = number;
    }

    @Override
    public boolean interpret(ConsoleContext context) {
        int value = valueOf(context.state());
        boolean result = switch (operator) {
            case "<" -> value < number;
            case ">" -> value > number;
            default -> value == number;
        };
        context.print(quantity + " " + team + " is " + value + ", so " + quantity + " " + team + " "
                + operator + " " + number + " is " + result);
        return result;
    }

    private int valueOf(GameStateDto state) {
        return switch (quantity) {
            case "gold" -> team == Team.BLUE ? state.blueGold : state.redGold;
            case "castle" -> team == Team.BLUE ? state.blueCastleHp : state.redCastleHp;
            case "soldiers" -> countSoldiers(state);
            default -> countTowers(state);
        };
    }

    private int countSoldiers(GameStateDto state) {
        int count = 0;
        for (SoldierDto soldier : state.soldiers) {
            if (soldier.team == team) {
                count++;
            }
        }
        return count;
    }

    private int countTowers(GameStateDto state) {
        int count = 0;
        for (TowerDto tower : state.towers) {
            if (tower.team == team) {
                count++;
            }
        }
        return count;
    }
}
