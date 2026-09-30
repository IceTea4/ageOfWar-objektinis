package lt.ktu.ageofwar.demo;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.server.Soldier;
import lt.ktu.ageofwar.server.SoldierFactory;

/** Factory demo: the client code only passes a {@link SoldierType}; the factory picks the class. */
public class FactoryDemo {
    public static void main(String[] args) {
        SoldierFactory factory = new SoldierFactory();
        int id = 1;
        for (Team team : Team.values()) {
            for (SoldierType type : SoldierType.values()) {
                Soldier soldier = factory.createSoldier(type, id++, team);
                System.out.printf("createSoldier(%-8s, %-4s) -> %-9s hp=%-3d damage=%-2d speed=%-3.0f range=%.0f%n",
                        type, team, soldier.getClass().getSimpleName(), soldier.getHp(),
                        soldier.getType().damage, soldier.getType().speed, soldier.getType().range);
            }
        }
    }
}
