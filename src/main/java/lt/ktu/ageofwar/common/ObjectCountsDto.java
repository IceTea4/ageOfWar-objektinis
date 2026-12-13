package lt.ktu.ageofwar.common;

/** Counts of one team's map objects, calculated by the server's counting visitor. */
public class ObjectCountsDto {
    public int soldiers;
    public int arrowTowers;
    public int cannonTowers;
    public int castles;

    public ObjectCountsDto(int soldiers, int arrowTowers, int cannonTowers, int castles) {
        this.soldiers = soldiers;
        this.arrowTowers = arrowTowers;
        this.cannonTowers = cannonTowers;
        this.castles = castles;
    }
}
