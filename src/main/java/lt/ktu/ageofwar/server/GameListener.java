package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

public interface GameListener {
    default void onGameStarted(){
    }

    default void onCastleDamaged(Team team, int newHp){
    }

    default void onSoldierKilled(Team killerTeam, SoldierType dyingSoldierType){
    }

    default void onGameOver(String winner){
    }
}
