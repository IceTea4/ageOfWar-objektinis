package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.GamePhase;
import lt.ktu.ageofwar.common.GameStateDto;
import lt.ktu.ageofwar.common.ObjectCountsDto;
import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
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
    /** R21: towers stand next to the road - not on it (road is 34 px wide) and not too far from it. */
    public static final double MIN_TOWER_ROAD_DISTANCE = 17 + Tower.RADIUS;
    public static final double MAX_TOWER_ROAD_DISTANCE = 90;
    public static final double TOWER_SELL_REFUND = 0.5;

    private final GamePath path;
    private final Map<Team, Player> players = new EnumMap<>(Team.class);
    private final Map<Team, Castle> castles = new EnumMap<>(Team.class);
    private final Map<Team, Territory> territories = new EnumMap<>(Team.class);
    private final List<Soldier> soldiers = new ArrayList<>();
    /** Towers by id, in the order they were placed. */
    private final Map<Integer, Tower> towers = new LinkedHashMap<>();
    private final SoldierCreator soldierFactory;
    private final TowerDirector towerDirector;
    private final List<GameListener> listeners = new ArrayList<>();
    /** Chain of Responsibility: every tower placement must get past all of these checks, in this order. */
    private final PlacementCheck placementChain = createPlacementChain();
    /** State: the current phase of the match; it decides what start/tick/abort do and when to move on. */
    private GameState state;
    private String winner;
    private int nextSoldierId;
    private int nextTowerId;

    public Game(GamePath path) {
        this(path, new SoldierFactory(), new TowerDirector());
    }

    public Game(GamePath path, SoldierCreator soldierFactory, TowerDirector towerDirector) {
        this.path = path;
        this.soldierFactory = soldierFactory;
        this.towerDirector = towerDirector;
        reset();
    }

    public synchronized GamePhase getPhase() {
        return state.phase();
    }

    /** Back to the lobby with fresh, symmetric starting conditions (R5, R9, R31) - from any state. */
    public synchronized void reset() {
        prepareNewMatch();
        changeState(new WaitingState());
    }

    /** Both players are in; what happens depends on the current state. */
    public synchronized void start() {
        state.start(this);
    }

    /** A player connected; what happens depends on the current state. */
    public synchronized void playerJoined() {
        state.playerJoined(this);
    }

    /**
     * A player left (R4); what happens depends on the current state.
     *
     * @return true if this ended a match that was going on
     */
    public synchronized boolean abort() {
        return state.abort(this);
    }

    /** Called only by the states: switches to the next state. */
    void changeState(GameState next) {
        if (state != null) {
            GameLogger.getInstance().log("Game state: " + state.phase() + " -> " + next.phase());
        }
        state = next;
    }

    /** Fresh, symmetric starting conditions (R5, R9, R31); does not change the state. */
    void prepareNewMatch() {
        for (Team team : Team.values()) {
            TeamFactory factory = createTeamFactory(team);
            players.put(team, factory.createPlayer(START_GOLD));
            castles.put(team, factory.createCastle(CASTLE_HP));
            territories.put(team, factory.createTerritory());
        }
        soldiers.clear();
        towers.clear();
        nextSoldierId = 1;
        nextTowerId = 1;
        winner = null;
    }

    /** R12, R13, R17, R20, R38: invalid purchases are ignored and change nothing. */
    public synchronized boolean buySoldier(Team team, SoldierType type) {
        if (!state.allowsPlayerActions() ||type == null) {
            return false;
        }
        Player player = players.get(team);
        if (!player.canAfford(type.cost) || countSoldiers(team) >= MAX_SOLDIERS_PER_PLAYER) {
            return false;
        }
        player.spend(type.cost);
        Soldier soldier = soldierFactory.createSoldier(type, nextSoldierId++, team);
        updatePosition(soldier);
        soldiers.add(soldier);
        return true;
    }

    /** R21, R22, R12, R13: builds a tower next to the road on the player's own half. */
    public synchronized boolean buildTower(Team team, TowerType type, double x, double y) {
        return buildTowerForCommand(team, type, x, y) >= 0;
    }

    synchronized int buildTowerForCommand(Team team, TowerType type, double x, double y) {
        if (type == null || !canPlaceTower(team, x, y, type.cost)) {
            return -1;
        }
        Player player = players.get(team);
        player.spend(type.cost);
        Tower tower = towerDirector.construct(createTowerBuilder(type), nextTowerId++, team, x, y);
        towers.put(tower.getId(), tower);
        GameLogger.getInstance().log(team + " built " + type + " tower #" + tower.getId());
        return tower.getId();
    }

    synchronized int copyTowerForCommand(Team team, int towerId, double x, double y) {
        Tower original = findTower(team, towerId);
        if (original == null || !canPlaceTower(team, x, y, original.getType().cost)) {
            return -1;
        }
        Player player = players.get(team);
        Tower copy = original.deepCopy(nextTowerId++);
        copy.setPosition(x, y);
        player.spend(copy.getType().cost);
        towers.put(copy.getId(), copy);
        GameLogger.getInstance().log(team + " copied tower #" + towerId + " as #" + copy.getId());
        return copy.getId();
    }

    /** R25: the tower disappears and half of its price is returned. */
    public synchronized boolean sellTower(Team team, int towerId) {
        return sellTowerForCommand(team, towerId) != null;
    }

    /**
     * Sells the tower and returns its sealed snapshot (Memento), taken just before it was removed,
     * so the command can undo the sale later. Returns null if the tower could not be sold.
     */
    synchronized Tower.Memento sellTowerForCommand(Team team, int towerId) {
        Tower tower = findTower(team, towerId);
        if (!state.allowsPlayerActions() || tower == null) {
            return null;
        }
        Tower.Memento snapshot = tower.save();
        towers.remove(tower.getId());
        players.get(team).earn(tower.getType().cost * TOWER_SELL_REFUND);
        GameLogger.getInstance().log(team + " sold tower #" + towerId);
        return snapshot;
    }

    public synchronized boolean undoBuildTower(Team team, int towerId) {
        Tower tower = findTower(team, towerId);
        if (!state.allowsPlayerActions() ||tower == null) {
            return false;
        }
        towers.remove(tower.getId());
        players.get(team).earn(tower.getType().cost * TOWER_SELL_REFUND);
        return true;
    }

    /**
     * Brings a sold tower back from its memento. {@code Game} cannot read the memento either -
     * only {@link Tower#restore} can - so it checks the rebuilt tower before putting it on the map.
     * The player pays back the refund they got for selling it.
     */
    public synchronized boolean undoSellTower(Team team, Tower.Memento memento) {
        if (memento == null) {
            return false;
        }
        Tower tower = Tower.restore(memento);
        if (tower.getTeam() != team || findTower(team, tower.getId()) != null) {
            return false;
        }
        double refund = tower.getType().cost * TOWER_SELL_REFUND;
        if (!canPlaceTower(team, tower.getX(), tower.getY(), refund)) {
            return false;
        }
        players.get(team).spend(refund);
        towers.put(tower.getId(), tower);
        GameLogger.getInstance().log(team + " restored tower #" + tower.getId() + " from its memento");
        return true;
    }

    /** R24: swaps the tower's targeting strategy while the game is running. */
    public synchronized boolean setTargeting(Team team, int towerId, TargetingType targeting) {
        Tower tower = findTower(team, towerId);
        if (!state.allowsPlayerActions() ||tower == null || targeting == null) {
            return false;
        }
        tower.setTargeting(createStrategy(targeting));
        GameLogger.getInstance().log(team + " tower #" + towerId + " now targets " + targeting);
        return true;
    }

    public synchronized TargetingType getTargeting(Team team, int towerId) {
        Tower tower = findTower(team, towerId);
        return tower == null ? null : tower.getTargeting().getType();
    }

    Tower findTowerForCommand(Team team, int towerId) {
        return findTower(team, towerId);
    }

    private static TargetingStrategy createStrategy(TargetingType targeting) {
        return switch (targeting) {
            case NEAREST -> new NearestTargetStrategy();
            case WEAKEST -> new WeakestTargetStrategy();
            case STRONGEST -> new StrongestTargetStrategy();
            case FIRST -> new FirstTargetStrategy();
        };
    }

    private static TeamFactory createTeamFactory(Team team) {
        return switch (team) {
            case BLUE -> new BlueTeamFactory();
            case RED -> new RedTeamFactory();
        };
    }

    /** Builds the chain once; adding a new placement rule means adding one more link here. */
    private static PlacementCheck createPlacementChain() {
        PlacementCheck first = new GameRunningCheck();
        first.linkWith(new CoordinatesCheck())
                .linkWith(new GoldCheck())
                .linkWith(new TerritoryCheck())
                .linkWith(new RoadDistanceCheck())
                .linkWith(new TowerOverlapCheck());
        return first;
    }

    /** R12, R13, R21, R22: hands the request to the first check; it travels along the chain until a check rejects it. */
    private boolean canPlaceTower(Team team, double x, double y, double cost) {
        PlacementRequest request = new PlacementRequest(team, x, y, cost, state.phase(), players.get(team),
                territories.get(team), path, List.copyOf(towers.values()));
        return placementChain.check(request);
    }

    private Tower findTower(Team team, int towerId) {
        Tower tower = towers.get(towerId);
        return tower != null && tower.getTeam() == team ? tower : null;
    }

    /** One step of the server game loop; what happens depends on the current state. */
    public synchronized void tick(double dt) {
        state.tick(this, dt);
    }

    /** Called only by {@link RunningState}: gold, soldiers and towers move on by dt seconds. */
    void simulate(double dt) {
        GameIterator<Player> playerIterator = createPlayerIterator();
        while (playerIterator.hasNext()) {
            playerIterator.next().earn(GOLD_PER_SECOND * dt);
        }
        updateSoldiers(dt);
        for (Soldier soldier : soldiers) {
            updatePosition(soldier);
        }
        updateTowers(dt);
        soldiers.removeIf(s -> !s.isAlive());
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
                    enemy.takeDamage(soldier.getDamage());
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
                    Castle enemyCastle = castles.get(soldier.getTeam().opponent());
                    enemyCastle.takeDamage(soldier.getDamage());
                    notifyCastleDamage(enemyCastle.getTeam(), Math.max(0, enemyCastle.getHp()));
                }
                continue;
            }

            // R18, R19: move by own speed, never past the ally ahead or the enemy front.
            double limit = Math.min(path.length(), enemyProgress);
            Soldier ally = allyAhead(soldier);
            if (ally != null) {
                limit = Math.min(limit, ally.getProgress() - SOLDIER_SPACING);
            }
            double next = Math.min(soldier.getProgress() + soldier.getSpeed() * dt, limit);
            if (next > soldier.getProgress()) {
                soldier.setProgress(next);
            }
        }
    }

    /** R23: every tower shoots the enemy picked by its targeting strategy (a cannon can hit several). */
    private void updateTowers(double dt) {
        GameIterator<Tower> towerIterator = createTowerIterator();
        while (towerIterator.hasNext()) {
            Tower tower = towerIterator.next();
            tower.reload(dt);
            for (Soldier hit : tower.fire(soldiers)) {
                if (!hit.isAlive()) {
                    players.get(tower.getTeam()).earn(hit.getType().goldValue); // R11
                    notifySoldierKilled(tower.getTeam(), hit.getType());
                }
            }
        }
    }

    /** BLUE walks from the start of the road, RED from the end (R17). */
    private void updatePosition(Soldier soldier) {
        double distance = castles.get(soldier.getTeam()).roadDistance(path, soldier.getProgress());
        PathPoint p = path.pointAt(distance);
        soldier.setPosition(p.x, p.y);
    }

    private Soldier frontSoldier(Team team) {
        Soldier front = null;
        GameIterator<Soldier> teamSoldiers = createSoldierIterator(team, true);
        while (teamSoldiers.hasNext()) {
            Soldier s = teamSoldiers.next();
            if (front == null || s.isAheadOf(front)) {
                front = s;
            }
        }
        return front;
    }

    private Soldier allyAhead(Soldier soldier) {
        Soldier closest = null;
        GameIterator<Soldier> allies = createSoldierIterator(soldier.getTeam(), true);
        while (allies.hasNext()) {
            Soldier s = allies.next();
            if (s != soldier && s.isAheadOf(soldier) && (closest == null || closest.isAheadOf(s))) {
                closest = s;
            }
        }
        return closest;
    }

    /**
     * Iterator - factory method of the aggregate: walks the soldiers' list.
     *
     * @param team      only this team's soldiers, or null for both teams
     * @param onlyAlive skip soldiers that died this tick but are not removed yet
     */
    GameIterator<Soldier> createSoldierIterator(Team team, boolean onlyAlive) {
        return new SoldierIterator(soldiers, team, onlyAlive);
    }

    /** Iterator - factory method of the aggregate: walks the towers' map, in the order they were placed. */
    GameIterator<Tower> createTowerIterator() {
        return new TowerIterator(towers);
    }

    /** Iterator - factory method of the aggregate: walks the players' map, BLUE first. */
    GameIterator<Player> createPlayerIterator() {
        return new TeamMapIterator<>(players);
    }

    /** Iterator - factory method of the aggregate: walks the castles' map, BLUE first. */
    GameIterator<Castle> createCastleIterator() {
        return new TeamMapIterator<>(castles);
    }

    private int countSoldiers(Team team) {
        ObjectCountVisitor counter = new ObjectCountVisitor(team);
        visitAll(counter);
        return counter.getSoldierCount();
    }

    /** Visitor - ObjectStructure: shows the visitor every castle, tower and soldier on the map. */
    public synchronized void visitAll(GameObjectVisitor visitor) {
        GameIterator<Castle> castleIterator = createCastleIterator();
        while (castleIterator.hasNext()) {
            castleIterator.next().accept(visitor);
        }
        GameIterator<Tower> towerIterator = createTowerIterator();
        while (towerIterator.hasNext()) {
            towerIterator.next().accept(visitor);
        }
        GameIterator<Soldier> soldierIterator = createSoldierIterator(null, false);
        while (soldierIterator.hasNext()) {
            soldierIterator.next().accept(visitor);
        }
    }

    /** R33, R34: "BLUE", "RED" or "DRAW" once a castle is destroyed, otherwise null. */
    String findWinner() {
        boolean blueDestroyed = castles.get(Team.BLUE).isDestroyed();
        boolean redDestroyed = castles.get(Team.RED).isDestroyed();
        if (!blueDestroyed && !redDestroyed) {
            return null;
        }
        return blueDestroyed && redDestroyed ? "DRAW" : blueDestroyed ? Team.RED.name() : Team.BLUE.name();
    }

    /** Called only by {@link RunningState} when it hands over to {@link OverState}. */
    void declareWinner(String winner) {
        this.winner = winner;
        TeamSummaryVisitor summary = new TeamSummaryVisitor();
        visitAll(summary);
        GameLogger.getInstance().log(summary.summary());
        notifyGameOver(winner);
    }

    public synchronized GameStateDto snapshot() {
        GameStateDto dto = new GameStateDto();
        dto.phase = state.phase();
        dto.countdown = state.secondsUntilStart();
        dto.winner = winner;
        GameIterator<Player> playerIterator = createPlayerIterator();
        while (playerIterator.hasNext()) {
            playerIterator.next().writeTo(dto);
        }
        visitAll(new SnapshotVisitor(dto));
        dto.maxSoldiersPerPlayer = MAX_SOLDIERS_PER_PLAYER;
        for (Team team : Team.values()) {
            ObjectCountVisitor counter = new ObjectCountVisitor(team);
            visitAll(counter);
            ObjectCountsDto counts = new ObjectCountsDto(counter.getSoldierCount(),
                    counter.getArrowTowerCount(), counter.getCannonTowerCount(), counter.getCastleCount());
            if (team == Team.BLUE) {
                dto.blueCounts = counts;
            } else {
                dto.redCounts = counts;
            }
        }
        return dto;
    }
    /** Called by {@link CountdownState} when the match actually begins. */
    void notifyGameStarted() {
        for (GameListener listener : listeners) {
            listener.onGameStarted();
        }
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
    private static TowerBuilder createTowerBuilder(TowerType type) {
        return switch (type) {
            case CANNON -> new CannonTowerBuilder();
            case ARROW -> new ArrowTowerBuilder();
        };
    }
}
