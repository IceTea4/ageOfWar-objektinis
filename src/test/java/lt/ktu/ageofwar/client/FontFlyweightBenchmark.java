package lt.ktu.ageofwar.client;

import com.sun.management.ThreadMXBean;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.management.ManagementFactory;

public class FontFlyweightBenchmark {
    private static final ThreadMXBean MEMORY =
            (ThreadMXBean) ManagementFactory.getThreadMXBean();

    public static void main(String[] args) {
        MEMORY.setThreadAllocatedMemoryEnabled(true);
        BufferedImage image = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        TeamStyle style = new BlueTeamStyle();
        GameObjectView before = new SoldierViewWithoutFlyweight(style);
        GameObjectView after = new SoldierView(style);

        // Warm up both drawing variants before measuring.
        draw(graphics, before, 20_000);
        draw(graphics, after, 20_000);

        measure("Without Flyweight", graphics, before);
        measure("With Flyweight", graphics, after);
        graphics.dispose();
    }

    private static void measure(String name, Graphics2D graphics, GameObjectView view) {
        long threadId = Thread.currentThread().getId();
        long memoryBefore = MEMORY.getThreadAllocatedBytes(threadId);
        long start = System.nanoTime();

        draw(graphics, view, 100_000);

        double timeMs = (System.nanoTime() - start) / 1_000_000.0;
        long allocatedBytes = MEMORY.getThreadAllocatedBytes(threadId) - memoryBefore;
        System.out.println(name
                + ": " + timeMs + " ms, " + allocatedBytes + " allocated bytes");
    }

    private static void draw(Graphics2D graphics, GameObjectView view, int count) {
        for (int i = 0; i < count; i++) {
            view.draw(graphics, 32, 16, "A");
        }
    }
}
