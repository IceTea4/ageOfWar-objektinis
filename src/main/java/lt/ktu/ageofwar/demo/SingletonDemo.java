package lt.ktu.ageofwar.demo;

import lt.ktu.ageofwar.server.GameLogger;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

/**
 * Singleton "thread safe" demo: many threads ask for the instance at exactly the same moment.
 * The thread-safe {@link GameLogger} is created once; a naive singleton without locking is
 * created several times.
 */
public class SingletonDemo {
    private static final int THREADS = 20;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Thread-safe GameLogger (double-checked locking) ===");
        Set<Object> loggers = runConcurrently(() -> {
            GameLogger logger = GameLogger.getInstance();
            logger.log("got instance @" + Integer.toHexString(System.identityHashCode(logger)));
            return logger;
        });
        System.out.println("Distinct instances: " + loggers.size()
                + ", constructor calls: " + GameLogger.getCreatedCount()
                + ", messages logged: " + GameLogger.getInstance().getMessageCount());

        System.out.println();
        System.out.println("=== Naive singleton (no synchronization) for comparison ===");
        Set<Object> naive = runConcurrently(NaiveSingleton::getInstance);
        System.out.println("Distinct instances: " + naive.size()
                + ", constructor calls: " + NaiveSingleton.created + "  <- broken, should be 1");
    }

    /** Starts all threads, releases them at the same time and collects the instances they got. */
    private static Set<Object> runConcurrently(java.util.function.Supplier<Object> getInstance) throws InterruptedException {
        Set<Object> instances = ConcurrentHashMap.newKeySet();
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            Thread t = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    return;
                }
                instances.add(getInstance.get());
            }, "worker-" + i);
            threads.add(t);
            t.start();
        }
        start.countDown();
        for (Thread t : threads) {
            t.join();
        }
        return instances;
    }

    private static class NaiveSingleton {
        static volatile int created;
        private static NaiveSingleton instance;

        private NaiveSingleton() {
            created++;
            try {
                Thread.sleep(10); // slow constructor makes the race easy to see
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        static NaiveSingleton getInstance() {
            if (instance == null) {
                instance = new NaiveSingleton();
            }
            return instance;
        }
    }
}
