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
| Builder | `TowerBuilder` → `ArrowTowerBuilder`, `CannonTowerBuilder`; director `TowerDirector`; product `Tower` |
| Prototype | `Tower.shallowCopy(int)`, `Tower.deepCopy(int)`; mutable position stored in `PathPoint`; copying requested through `CopyTowerCommand` |
| Command | `ICommand` → `BuySoldierCommand`, `BuildTowerCommand`, `CopyTowerCommand`, `SellTowerCommand`, `SetTargetingCommand`; invoker `GameFacade` with per-player undo history (buying soldiers is not undoable) |
| Adapter | Target `GameMessageCodec`; adapter `GameMessageAdapter`; adaptee `GsonMessageSerializer`; client `GameServer` |
| Bridge | Abstraction `GameObjectView` → `SoldierView`, `TowerView`, `CastleView`; implementation interface `TeamStyle` → `BlueTeamStyle`, `RedTeamStyle` |

### Prototype
Existing towers act as prototypes: **Copy** creates a new tower with its own ID while preserving the type and targeting strategy.
`Game` uses `Tower.deepCopy()` to give the copy its own `PathPoint` position; `shallowCopy()` shares that position, so moving the copy also moves the original.

### Adapter
The adapter separates server message handling from the Gson-based serializer through `GameMessageCodec`.
`GameMessageAdapter` exposes two methods, `readCommand()` and `writeMessage()`, and adapts calls to the serializer's three methods: `parseJson()`, `toCommand()`, and `toJson()`.

### Bridge
Object drawing is separated from team-specific colors, outline colors, and castle symbols, so styles can change independently of the drawing classes.
`SoldierView`, `TowerView`, and `CastleView` use a `TeamStyle`; blue castles show a square and red castles a circle, with symbols drawn only inside castles.

## Not in the prototype yet
Tower upgrades, nicer graphics.
