package lt.ktu.ageofwar.server;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Singleton: one server-wide log. It is used from the WebSocket threads (players joining/leaving,
 * commands) and from the game loop thread (observer events), so creation must be thread safe.
 * Lazy initialisation with double-checked locking; {@code volatile} makes sure no thread sees
 * a half-constructed instance.
 */
public final class GameLogger {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    /** Only for the demo: proves the constructor runs exactly once. */
    private static final AtomicInteger CREATED = new AtomicInteger();

    private static volatile GameLogger instance;

    private int messageCount;

    private GameLogger() {
        CREATED.incrementAndGet();
    }

    public static GameLogger getInstance() {
        GameLogger result = instance;
        if (result == null) {
            synchronized (GameLogger.class) {
                result = instance;
                if (result == null) {
                    instance = result = new GameLogger();
                }
            }
        }
        return result;
    }

    /** Synchronized so lines from different threads are never interleaved. */
    public synchronized void log(String message) {
        messageCount++;
        System.out.printf("[%s][%s] %s%n", LocalTime.now().format(TIME), Thread.currentThread().getName(), message);
    }

    public synchronized int getMessageCount() {
        return messageCount;
    }

    public static int getCreatedCount() {
        return CREATED.get();
    }
}
