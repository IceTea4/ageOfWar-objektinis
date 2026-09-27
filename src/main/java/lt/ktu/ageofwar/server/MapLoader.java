package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Json;
import lt.ktu.ageofwar.common.MapDto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Loads the map from a JSON file (R8). */
public final class MapLoader {
    private MapLoader() {
    }

    public static MapDto load(Path file) throws IOException {
        MapDto map = Json.GSON.fromJson(Files.readString(file), MapDto.class);
        if (map == null || map.path == null || map.path.size() < 2) {
            throw new IOException("Map file " + file + " must contain a path with at least 2 points");
        }
        return map;
    }
}
