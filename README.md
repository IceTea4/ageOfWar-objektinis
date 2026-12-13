# Age of War – prototype

Minimal 2-player network prototype for T120B516 (Java 17, Swing, WebSockets, JSON).

## Open in IntelliJ IDEA
File → Open → select this folder (it is a Maven project; IntelliJ downloads the libraries).

## Run
1. Run configuration **Server** (starts on port 8887, map from `maps/default.json`).
2. Run configuration **Client** twice (two windows). Accept `localhost:8887`,
   or type the IP the server prints to play from another computer on the LAN.
3. Buy soldiers with the buttons at the bottom.
4. Towers: click a tower button, then click next to the road on your half of the map
   (right click cancels). Click your tower to select it, then change its targeting, sell it,
   or press **Copy** and choose a valid new position. Copying costs the full tower price.

## Structure
| Package | Contents |
|---|---|
| `lt.ktu.ageofwar.common` | Shared between client and server: message/DTO classes, `Team`, `SoldierType` balance table |
| `lt.ktu.ageofwar.server` | All game rules (`Game`), map loading, WebSocket server |
| `lt.ktu.ageofwar.client` | Swing window, drawing, WebSocket client (only renders + sends commands) |

## Design patterns
| Pattern | Classes |
|---|---|
| Facade | `GameFacade`; clients: `GameServer`, `GameAdminClient`; subsystems: `Game`, `GamePath`, `TowerDirector` |
| Observer | `GameListener`, `ConsoleLogListener`, `StatsListener` |
| Singleton (thread safe) | `GameLogger` |
| Factory Method | `SoldierCreator` ← `SoldierFactory` → `Infantry`, `Archer`, `Knight` |
| Abstract Factory | `TeamFactory` → `BlueTeamFactory`, `RedTeamFactory`; products `Player`, `Castle`, `Territory` → `Blue*` / `Red*` |
| Decorator | `SoldierDecorator` → `ShieldedSoldier` → `StrongSoldier` → `FastSoldier`, decorating `Knight` through three composable levels without adding a new `SoldierType` |
| Strategy | `TargetingStrategy` → `Nearest/Weakest/Strongest/FirstTargetStrategy`, context `Tower` |
| Builder | `TowerBuilder` → `ArrowTowerBuilder`, `CannonTowerBuilder`; director `TowerDirector`; products `ArrowTower`, `CannonTower` |
| Prototype | `Tower.shallowCopy(int)`, `Tower.deepCopy(int)` (each tower class makes a copy of itself in `copyWith`); mutable position stored in `PathPoint`; copying requested through `CopyTowerCommand` |
| Command | `ICommand` → `BuySoldierCommand`, `BuildTowerCommand`, `CopyTowerCommand`, `SellTowerCommand`, `SetTargetingCommand`; invoker `GameFacade` with per-player undo history (buying soldiers is not undoable) |
| Adapter | Target `GameMessageCodec`; adapter `GameMessageAdapter`; adaptee `GsonMessageSerializer`; client `GameServer` |
| Bridge | Abstraction `GameObjectView` → `SoldierView`, `TowerView`, `CastleView`; implementation interface `TeamStyle` → `BlueTeamStyle`, `RedTeamStyle` |
| Chain of Responsibility | Handler `PlacementCheck` → `GameRunningCheck` → `CoordinatesCheck` → `GoldCheck` → `TerritoryCheck` → `RoadDistanceCheck` → `TowerOverlapCheck`; request `PlacementRequest`; client `Game` (building, copying and undoing a sale of a tower). The server log names the check that rejected a placement. Forwarding by default: the final `PlacementCheck.check()` passes the request on itself, each check only returns its problem from `findProblem()`, so a new check cannot break the chain; reaching the end means every check passed |
| Template Method | Abstract class `Tower`, final template method `fire()` (reloaded? → choose target → `hit()` → if `reportsShots()` then report shot → start reload); primitive operation `hit()` is abstract, hook `reportsShots()` returns false by default; final concrete classes `ArrowTower` (hits one soldier, keeps the hook off) and `CannonTower` (also splashes enemies within 40 px for half damage, turns the hook on so each shot is logged). The "choose target" step uses the Strategy pattern |
| State | Interface `GameState` → `WaitingState`, `CountdownState`, `RunningState`, `OverState`; context `Game` hands `start()`, `tick()`, `playerJoined()` and `abort()` to its current state, and the states switch to the next one themselves (diagram below). `GameServer` has no state checks of its own: the state decides what a joining player means and whether a leaving player ended a match. The server log prints every transition |
| Visitor | Visitor `GameObjectVisitor` with one overloaded `visit(...)` per element type (`Soldier`, `ArrowTower`, `CannonTower`, `Castle`); each element's `accept()` calls `visitor.visit(this)` → `SnapshotVisitor` (builds the state sent to players every tick), `SoldierCountVisitor` (100-soldier limit), `TeamSummaryVisitor` (end-of-match summary in the server log); elements implement `MapObject.accept()` (`Soldier`, `ArrowTower`, `CannonTower`, `Castle`); object structure `Game.visitAll()` |
| Memento | Originator `Tower` (`save()`, `Tower.restore()`); narrow interface `Tower.Memento` (public, sealed, no methods: a caretaker can only hold and pass it back, and no other class can implement it); wide interface `Tower.WideMemento` and the memento itself, record `Tower.Snapshot`, are private, so only `Tower` can read or create one; caretaker `SellTowerCommand`, which keeps the sold tower's memento for Undo and brings it back with the same id, position, targeting and reload timer |
| Proxy | Subject `ICommand` → real commands `BuySoldierCommand`, `BuildTowerCommand`, `CopyTowerCommand`, `SellTowerCommand`, `SetTargetingCommand`; protection proxy `CommandAccessProxy` implements the same interface, wraps one command and asks `CommandPolicy` first; the policy allows at most one command per team per server tick (50 ms) and counts what it allowed and blocked; client `GameFacade.handleCommand` creates one proxy per command, the undo history keeps the proxy (so Undo goes through it too), and `UNDO` bypasses the limiter |

### State diagram

```mermaid
stateDiagram-v2
    [*] --> Waiting
    Waiting --> Countdown : start() - second player joined
    Countdown --> Running : tick() - 3 s have passed
    Countdown --> Over : abort() - a player left
    Running --> Over : tick() - a castle was destroyed
    Running --> Over : abort() - a player left
    Over --> Countdown : start() - rematch
    Over --> Waiting : playerJoined() - new player joins after the game ended
```

| State | Players can buy / build | Time moves (gold, soldiers, towers) | Shown to players |
|---|---|---|---|
| Waiting | no | no | "Waiting for the second player..." |
| Countdown | no | no | "Starting in 3... 2... 1..." |
| Running | yes | yes | the game |
| Over | no | no | "You win!" / "You lose!" / "Draw!" |

**State vs Strategy:** both swap an object to change behaviour. With Strategy the *client* chooses the object (the player picks a tower's targeting) and it never changes by itself. With State the *states* choose the next state themselves when something happens (countdown ends, castle falls, player leaves); `Game` never decides which state comes next.

## Not in the prototype yet
Tower upgrades, nicer graphics.
