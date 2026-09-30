package lt.ktu.ageofwar.common;

/** Which target selection rule a tower uses (R24). The server maps each value to a strategy object. */
public enum TargetingType {
    NEAREST, WEAKEST, STRONGEST, FIRST
}
