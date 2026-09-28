package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.SoldierDto;
import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * All game rules live here, on the server (R35). Methods are synchronized because
 * the game loop thread and the WebSocket thread both touch the state.
 */
public class Game {
    public static final int START_GOLD = 10;
    public static final double GOLD_PER_SECOND = 1.0;
    public static final int CASTLE_HP = 1000;
    public static final int MAX_SOLDIERS_PER_PLAYER = 100;
    public static final double SOLDIER_SPACING = 20;

    private final GamePath path;
    private final Map<Team, Player> players = new EnumMap<>(Team.class);
    private final Map<Team, Castle> castles = new EnumMap<>(Team.class);
    private final List<Soldier> soldiers = new ArrayList<>();
    private final List<GameListener> listeners = new ArrayList<>();
    private GamePhase phase;
    private String winner;
    private int nextSoldierId;

    public Game(GamePath path) {
        this.path = path;
        reset();
    }

    public synchronized GamePhase getPhase() {
        return phase;
    }

    /** Back to the lobby with fresh, symmetric starting conditions (R5, R9, R31). */
    public synchronized void reset() {
        for (Team team : Team.values()) {
            players.put(team, new Player(team, START_GOLD));
            castles.put(team, new Castle(team, CASTLE_HP));
        }
        soldiers.clear();
        nextSoldierId = 1;
        winner = null;
        phase = GamePhase.WAITING;
    }

    public synchronized void start() {
        reset();
        phase = GamePhase.RUNNING;
    }

    /** Ends the game without a winner, e.g. when a player disconnects (R4). */
    public synchronized void abort() {
        phase = GamePhase.OVER;
    }

    /** R12, R13, R17, R20, R38: invalid purchases are ignored and change nothing. */
    public synchronized boolean buySoldier(Team team, SoldierType type) {
        if (phase != GamePhase.RUNNING || type == null) {
            return false;
        }
        Player player = players.get(team);
        if (!player.canAfford(type.cost) || countSoldiers(team) >= MAX_SOLDIERS_PER_PLAYER) {
            return false;
        }
        player.spend(type.cost);
        soldiers.add(new Soldier(nextSoldierId++, team, type));
        return true;
    }

    public synchronized void tick(double dt) {
        if (phase != GamePhase.RUNNING) {
            return;
        }
        for (Player player : players.values()) {
            player.earn(GOLD_PER_SECOND * dt);
        }
        updateSoldiers(dt);
        soldiers.removeIf(s -> !s.isAlive());
        checkGameOver();
    }

    public synchronized void addListener(GameListener listener) {
        listeners.add(listener);
    }

    private void updateSoldiers(double dt) {
        // Front soldiers act first, so the ones behind react to the updated queue.
        List<Soldier> ordered = new ArrayList<>(soldiers);
        ordered.sort((a, b) -> Double.compare(b.getProgress(), a.getProgress()));

        for (Soldier soldier : ordered) {
            if (!soldier.isAlive()) {
                continue;
            }
            soldier.cooldown(dt);

            // R26, R27: fight the closest enemy if it is within range.
            Soldier enemy = frontSoldier(soldier.getTeam().opponent());
            double enemyProgress = enemy == null ? Double.MAX_VALUE : path.length() - enemy.getProgress();
            double distanceToEnemy = enemyProgress - soldier.getProgress();
            if (enemy != null && distanceToEnemy <= soldier.getType().range) {
                if (soldier.tryAttack()) {
                    enemy.takeDamage(soldier.getType().damage);
                    if (!enemy.isAlive()) {
                        players.get(soldier.getTeam()).earn(enemy.getType().goldValue); // R11
                        notifySoldierKilled(soldier.getTeam(), enemy.getType());
                    }
                }
                continue;
            }

            // R32: at the end of the road the soldier keeps hitting the enemy castle.
            if (soldier.getProgress() >= path.length()) {
                if (soldier.tryAttack()) {
                    notifyCastleDamage(soldier.getTeam().opponent(), castles.get(soldier.getTeam().opponent()).getHp());
                    castles.get(soldier.getTeam().opponent()).takeDamage(soldier.getType().damage);
                }
                continue;
            }

            // R18, R19: move by own speed, never past the ally ahead or the enemy front.
            double limit = Math.min(path.length(), enemyProgress);
            Soldier ally = allyAhead(soldier);
            if (ally != null) {
                limit = Math.min(limit, ally.getProgress() - SOLDIER_SPACING);
            }
            double next = Math.min(soldier.getProgress() + soldier.getType().speed * dt, limit);
            if (next > soldier.getProgress()) {
                soldier.setProgress(next);
            }
        }
    }

    private Soldier frontSoldier(Team team) {
        Soldier front = null;
        for (Soldier s : soldiers) {
            if (s.getTeam() == team && s.isAlive() && (front == null || s.isAheadOf(front))) {
                front = s;
            }
        }
        return front;
    }

    private Soldier allyAhead(Soldier soldier) {
        Soldier closest = null;
        for (Soldier s : soldiers) {
            if (s != soldier && s.getTeam() == soldier.getTeam() && s.isAlive() && s.isAheadOf(soldier)
                    && (closest == null || closest.isAheadOf(s))) {
                closest = s;
            }
        }
        return closest;
    }

    private int countSoldiers(Team team) {
        int count = 0;
        for (Soldier s : soldiers) {
            if (s.getTeam() == team) {
                count++;
            }
        }
        return count;
    }

    /** R33, R34. */
    private void checkGameOver() {
        boolean blueDestroyed = castles.get(Team.BLUE).isDestroyed();
        boolean redDestroyed = castles.get(Team.RED).isDestroyed();
        if (blueDestroyed || redDestroyed) {
            phase = GamePhase.OVER;
            winner = blueDestroyed && redDestroyed ? "DRAW" : blueDestroyed ? Team.RED.name() : Team.BLUE.name();
            notifyGameOver(winner);
        }
    }

    public synchronized GameStateDto snapshot() {
        GameStateDto dto = new GameStateDto();
        dto.phase = phase;
        dto.winner = winner;
        dto.blueGold = players.get(Team.BLUE).getGold();
        dto.redGold = players.get(Team.RED).getGold();
        dto.blueCastleHp = Math.max(0, castles.get(Team.BLUE).getHp());
        dto.redCastleHp = Math.max(0, castles.get(Team.RED).getHp());
        for (Soldier s : soldiers) {
            // BLUE walks from the start of the road, RED from the end (R17).
            double distance = s.getTeam() == Team.BLUE ? s.getProgress() : path.length() - s.getProgress();
            PathPoint p = path.pointAt(distance);
            SoldierDto sd = new SoldierDto();
            sd.id = s.getId();
            sd.team = s.getTeam();
            sd.type = s.getType();
            sd.x = p.x;
            sd.y = p.y;
            sd.hp = s.getHp();
            sd.maxHp = s.getType().hp;
            dto.soldiers.add(sd);
        }
        return dto;
    }
    private void notifyCastleDamage(Team team, int newHp) {
        for (GameListener listener : listeners) {
            listener.onCastleDamaged(team, newHp);
        }
    }
    private void notifySoldierKilled(Team killerTeam, SoldierType dyingSoldierType) {
        for (GameListener listener : listeners) {
            listener.onSoldierKilled(killerTeam, dyingSoldierType);
        }
    }
    private void notifyGameOver(String winner) {
        for (GameListener listener : listeners) {
            listener.onGameOver(winner);
        }
    }
}
