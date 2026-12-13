package lt.ktu.ageofwar.client;

import java.awt.Font;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Flyweight factory. Font is immutable; text, position and graphics stay outside it. */
public final class FontFactory {
    private static final Map<String, Font> FONTS = new ConcurrentHashMap<>();

    private FontFactory() {
    }

    /** Acquire once when a view initializes, then reuse the returned font while drawing. */
    public static Font get(String name, int style, int size) {
        String key = name + '\0' + style + '\0' + size;
        return FONTS.computeIfAbsent(key, ignored -> new Font(name, style, size));
    }
}
