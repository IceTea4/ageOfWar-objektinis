package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.ClientCommand;
import lt.ktu.ageofwar.common.PathPoint;
import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.TargetingType;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

//Demo benchmark for the Proxy pattern.
public final class ProxyBenchmark {
    private static final int WARMUP = 20_000;
    private static final int ITERATIONS = 200_000;
    private static final int RUNS = 5;
    private static final double TOWER_X = 165;
    private static final double TOWER_Y = 435;
    private static final int RETAINED = 200_000;

    private static final com.sun.management.ThreadMXBean THREADS =
            (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();

    /** Keeps the boolean results alive so that nothing in the loops can be optimised away. */
    private static long sink;

    private record Scenario(String name, Runnable body) {
    }

    private ProxyBenchmark() {
    }

    public static void main(String[] args) throws Exception {
        PrintStream out = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            run(out);
        } finally {
            System.setOut(out);
        }
    }

    private static void run(PrintStream out) throws Exception {
        GamePath path = new GamePath(List.of(
                new PathPoint(80, 480), new PathPoint(250, 480), new PathPoint(250, 150),
                new PathPoint(500, 150), new PathPoint(500, 450), new PathPoint(750, 450),
                new PathPoint(750, 200), new PathPoint(920, 200)));

        Game game = runningGame(path);
        GameFacade floodFacade = runningFacade(path);

        // A command that does nothing: shows the pattern's own cost without any game work.
        ICommand noop = new ICommand() {
            @Override
            public boolean execute(Game g, Team t) {
                return true;
            }
        };
        ICommand proxiedNoop = new CommandAccessProxy(noop, new CommandPolicy(0));
        ICommand gatedNoop = new CommandAccessProxy(noop, new CommandPolicy());
        CommandPolicy openPolicy = new CommandPolicy(0);

        // A build rejected by the placement chain (position far from the road), so no log line.
        ICommand failingBuild = new BuildTowerCommand(TowerType.ARROW, 10, 10);
        ICommand openBuild = new CommandAccessProxy(failingBuild, new CommandPolicy(0));

        // A command that really succeeds and writes one log line per execution.
        ICommand targeting = new SetTargetingCommand(1, TargetingType.NEAREST);
        ICommand openTargeting = new CommandAccessProxy(targeting, new CommandPolicy(0));
        ICommand gatedTargeting = new CommandAccessProxy(targeting, new CommandPolicy());
        ClientCommand targetingRequest = ClientCommand.setTargeting(1, TargetingType.NEAREST);

        List<Scenario> scenarios = List.of(
                new Scenario("no-op command, direct",
                        () -> sink += noop.execute(game, Team.BLUE) ? 1 : 0),
                new Scenario("no-op command, through proxy (gate open)",
                        () -> sink += proxiedNoop.execute(game, Team.BLUE) ? 1 : 0),
                new Scenario("CommandPolicy.allows, 50 ms gate",
                        () -> sink += openPolicy.allows(Team.BLUE) ? 1 : 0),
                new Scenario("no-op command, through proxy (50 ms gate)",
                        () -> sink += gatedNoop.execute(game, Team.BLUE) ? 1 : 0),
                new Scenario("BuildTower rejected, direct",
                        () -> sink += failingBuild.execute(game, Team.BLUE) ? 1 : 0),
                new Scenario("BuildTower rejected, through proxy",
                        () -> sink += openBuild.execute(game, Team.BLUE) ? 1 : 0),
                new Scenario("SetTargeting succeeds + logs, direct",
                        () -> sink += targeting.execute(game, Team.BLUE) ? 1 : 0),
                new Scenario("SetTargeting succeeds + logs, through proxy",
                        () -> sink += openTargeting.execute(game, Team.BLUE) ? 1 : 0),
                new Scenario("SetTargeting through proxy, 50 ms gate",
                        () -> sink += gatedTargeting.execute(game, Team.BLUE) ? 1 : 0),
                new Scenario("before proxy: from() + execute()",
                        () -> {
                            ICommand command = ICommand.from(targetingRequest);
                            sink += command != null && command.execute(game, Team.BLUE) ? 1 : 0;
                        }),
                new Scenario("now: GameFacade.handleCommand (flood)",
                        () -> {
                            floodFacade.handleCommand(Team.BLUE, targetingRequest);
                            sink++;
                        }));

        long[][] nanos = new long[scenarios.size()][RUNS];
        long[] allocated = new long[scenarios.size()];

        for (Scenario scenario : scenarios) {
            for (int i = 0; i < WARMUP; i++) {
                scenario.body().run();
            }
        }
        for (int run = 0; run < RUNS; run++) {
            for (int i = 0; i < scenarios.size(); i++) {
                long before = allocatedBytes();
                long start = System.nanoTime();
                for (int k = 0; k < ITERATIONS; k++) {
                    scenarios.get(i).body().run();
                }
                nanos[i][run] = System.nanoTime() - start;
                allocated[i] = allocatedBytes() - before;
            }
        }

        out.println("Proxy benchmark - " + ITERATIONS + " commands per run, " + RUNS + " runs (median),"
                + " warm-up " + WARMUP + " commands");
        out.println("CommandPolicy limit = " + CommandPolicy.MIN_INTERVAL_NANOS / 1_000_000 + " ms");
        out.println();
        out.printf(Locale.ROOT, "%-50s %10s %9s%n", "scenario", "ns/op", "B/op");
        for (int i = 0; i < scenarios.size(); i++) {
            long[] samples = nanos[i];
            Arrays.sort(samples);
            out.printf(Locale.ROOT, "%-50s %10.1f %9.1f%n",
                    scenarios.get(i).name(),
                    samples[RUNS / 2] / (double) ITERATIONS,
                    allocated[i] / (double) ITERATIONS);
        }

        // Only a negligible part of these got past the gate (the warm-up, plus one per run window).
        out.printf(Locale.ROOT,
                "%nGameFacade.handleCommand over %d calls: allowed=%d blocked=%d%n",
                WARMUP + (long) RUNS * ITERATIONS,
                floodFacade.getAllowedCommandCount(), floodFacade.getBlockedCommandCount());
        out.printf(Locale.ROOT, "sink=%d (keeps the JIT from deleting the loops)%n", sink);

        retained(out);
    }

    private static long allocatedBytes() {
        return THREADS.getCurrentThreadAllocatedBytes();
    }

    /** How much heap one proxy costs when it is kept alive (the undo history keeps them). */
    private static void retained(PrintStream out) throws InterruptedException {
        CommandPolicy shared = new CommandPolicy(0);
        ICommand subject = new BuySoldierCommand(SoldierType.INFANTRY);
        List<ICommand> keep = new ArrayList<>(RETAINED);

        System.gc();
        Thread.sleep(200);
        long before = usedHeap();
        for (int i = 0; i < RETAINED; i++) {
            keep.add(new CommandAccessProxy(subject, shared));
        }
        System.gc();
        Thread.sleep(200);
        long after = usedHeap();
        out.printf(Locale.ROOT, "%n%d retained proxies: %.1f MB = %.1f B each (approximate)%n",
                RETAINED, (after - before) / 1e6, (after - before) / (double) RETAINED);
        keep.clear();
    }

    private static long usedHeap() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private static Game runningGame(GamePath path) {
        Game game = new Game(path);
        game.start();
        game.tick(3.1);   // countdown over -> RUNNING
        game.tick(30.0);  // 30 gold -> enough for one Arrow Tower
        if (!game.buildTower(Team.BLUE, TowerType.ARROW, TOWER_X, TOWER_Y)) {
            throw new IllegalStateException("benchmark could not build its test tower");
        }
        return game;
    }

    private static GameFacade runningFacade(GamePath path) {
        GameFacade facade = new GameFacade(path);
        new GameAdminClient(facade).startGame();
        facade.tick(3.1);
        facade.tick(30.0);
        facade.handleCommand(Team.BLUE, ClientCommand.buildTower(TowerType.ARROW, TOWER_X, TOWER_Y));
        return facade;
    }
}
