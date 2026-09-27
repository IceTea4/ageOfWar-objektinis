package lt.ktu.ageofwar.common;

public enum Team {
    BLUE, RED;

    public Team opponent() {
        return this == BLUE ? RED : BLUE;
    }
}
