package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

import java.util.EnumMap;
import java.util.Map;

/**
 * Visitor - ConcreteVisitor: sums up what each team has on the map - castle HP, arrow and cannon
 * towers, living soldiers and how much gold all of it is worth. Logged when a match ends.
 */
public class TeamSummaryVisitor implements GameObjectVisitor {
    private final Map<Team, Integer> castleHp = new EnumMap<>(Team.class);
    private final Map<Team, Integer> arrowTowers = new EnumMap<>(Team.class);
    private final Map<Team, Integer> cannonTowers = new EnumMap<>(Team.class);
    private final Map<Team, Integer> soldiers = new EnumMap<>(Team.class);
    private final Map<Team, Integer> worth = new EnumMap<>(Team.class);

    public TeamSummaryVisitor() {
        for (Team team : Team.values()) {
            castleHp.put(team, 0);
            arrowTowers.put(team, 0);
            cannonTowers.put(team, 0);
            soldiers.put(team, 0);
            worth.put(team, 0);
        }
    }

    @Override
    public void visitSoldier(Soldier soldier) {
        if (soldier.isAlive()) {
            add(soldiers, soldier.getTeam(), 1);
            add(worth, soldier.getTeam(), soldier.getType().cost);
        }
    }

    @Override
    public void visitArrowTower(ArrowTower tower) {
        add(arrowTowers, tower.getTeam(), 1);
        add(worth, tower.getTeam(), tower.getType().cost);
    }

    @Override
    public void visitCannonTower(CannonTower tower) {
        add(cannonTowers, tower.getTeam(), 1);
        add(worth, tower.getTeam(), tower.getType().cost);
    }

    @Override
    public void visitCastle(Castle castle) {
        castleHp.put(castle.getTeam(), Math.max(0, castle.getHp()));
    }

    public String summary() {
        StringBuilder text = new StringBuilder("Summary:");
        for (Team team : Team.values()) {
            text.append(' ').append(team)
                    .append(" castle ").append(castleHp.get(team)).append(" hp, ")
                    .append(arrowTowers.get(team)).append(" arrow + ")
                    .append(cannonTowers.get(team)).append(" cannon towers, ")
                    .append(soldiers.get(team)).append(" soldiers, army worth ")
                    .append(worth.get(team)).append(" gold;");
        }
        return text.toString();
    }

    public int getWorth(Team team) {
        return worth.get(team);
    }

    private static void add(Map<Team, Integer> counts, Team team, int amount) {
        counts.put(team, counts.get(team) + amount);
    }
}
