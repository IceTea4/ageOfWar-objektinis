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

## Font Flyweight

`FontFactory` shares immutable `Font` objects by name, style and size. `SoldierView`
and `TowerView` share the same label font; `GamePanel` reuses targeting, HUD and
message fonts. Views acquire fonts once during initialization, outside drawing loops.
Text, coordinates, color and the graphics context remain external state. Previously,
each of the five drawing locations constructed a fresh font on every call.

Run the standalone benchmark from PowerShell (Java 17):

```powershell
mvn -q test
java '-Djava.awt.headless=true' -cp 'target/classes;target/test-classes' lt.ktu.ageofwar.client.FontFlyweightBenchmark
```

The benchmark uses `BlueTeamStyle` and draws the complete soldier to an offscreen
image through `GameObjectView.draw()`. It compares `SoldierViewWithoutFlyweight`
(the original `SoldierView` code from HEAD, copied into test sources) with the actual
current `SoldierView`, including its shared font. Both draw the same shapes and label.
It warms both paths once, then measures each once for 100,000 operations.
There are no assertions, repeated trials or median calculations. This simple
benchmark gives an approximate comparison; rerunning it can produce different timings.

Allocation is measured using the current thread's JVM allocation counter. It measures
temporary allocation volume, not live heap size or process memory. Setup and the
factory's retained fonts/cache are outside the measured interval; the shared version
still retains those few objects. Timing varies by machine and JVM; these results do
not establish whole-game FPS improvement. `SoldierType` remains the original enum.
