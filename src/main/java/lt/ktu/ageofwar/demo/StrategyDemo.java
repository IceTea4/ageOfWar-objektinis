package lt.ktu.ageofwar.demo;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;
import lt.ktu.ageofwar.server.FirstTargetStrategy;
import lt.ktu.ageofwar.server.NearestTargetStrategy;
import lt.ktu.ageofwar.server.Soldier;
import lt.ktu.ageofwar.server.SoldierCreator;
import lt.ktu.ageofwar.server.SoldierFactory;
import lt.ktu.ageofwar.server.StrongestTargetStrategy;
import lt.ktu.ageofwar.server.TargetingStrategy;
import lt.ktu.ageofwar.server.Tower;
import lt.ktu.ageofwar.server.WeakestTargetStrategy;

import java.util.List;

/**
 * Strategy demo: the same tower facing the same enemies picks a different target after its
 * targeting strategy is swapped at runtime (R24).
 */
public class StrategyDemo {
    public static void main(String[] args) {
        Tower tower = new Tower(1, Team.BLUE, TowerType.ARROW, 500, 300, new NearestTargetStrategy());
        System.out.println("BLUE " + tower.getType() + " tower at (500, 300), range " + tower.getType().range);

        SoldierCreator factory = new SoldierFactory();
        List<Soldier> enemies = List.of(
                enemy(factory, 1, SoldierType.INFANTRY, 540, 300, 300, 0),   // closest
                enemy(factory, 2, SoldierType.ARCHER, 500, 390, 500, 0),     // walked the furthest
                enemy(factory, 3, SoldierType.KNIGHT, 390, 300, 200, 0),     // most HP
                enemy(factory, 4, SoldierType.INFANTRY, 500, 180, 250, 45),  // wounded, least HP
                enemy(factory, 5, SoldierType.KNIGHT, 800, 300, 100, 0));    // out of range
        for (Soldier s : enemies) {
            System.out.printf("  enemy %-24s distance=%5.1f progress=%3.0f %s%n",
                    s, tower.distanceTo(s), s.getProgress(), tower.inRange(s) ? "" : "(out of range)");
        }
        System.out.println();

        List<TargetingStrategy> strategies = List.of(new NearestTargetStrategy(), new WeakestTargetStrategy(),
                new StrongestTargetStrategy(), new FirstTargetStrategy());
        for (TargetingStrategy strategy : strategies) {
            tower.setTargeting(strategy);
            Soldier target = tower.chooseTarget(enemies);
            System.out.printf("%-24s -> shoots %s%n", strategy.getClass().getSimpleName(), target);
        }
    }

    private static Soldier enemy(SoldierCreator factory, int id, SoldierType type, double x, double y,
                                 double progress, int damageTaken) {
        Soldier s = factory.createSoldier(type, id, Team.RED);
        s.setPosition(x, y);
        s.setProgress(progress);
        s.takeDamage(damageTaken);
        return s;
    }
}
