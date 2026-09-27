package lt.ktu.ageofwar.common;

import java.util.List;

/** Map description, loaded from maps/*.json on the server and sent to clients. */
public class MapDto {
    public int width;
    public int height;
    public List<PathPoint> path;
}
