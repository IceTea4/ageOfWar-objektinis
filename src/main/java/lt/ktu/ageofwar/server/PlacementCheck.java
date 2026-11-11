package lt.ktu.ageofwar.server;

/**
 * Chain of Responsibility - Handler: one rule about where a tower may be placed (R21, R22, R12).
 * Each check either rejects the request or passes it to the next check in the chain;
 * the tower is placed only if the request gets past the last one.
 * {@link Game} only talks to the first check and does not know how many follow.
 */
public abstract class PlacementCheck {
    private PlacementCheck next;

    /** Links {@code next} after this check and returns it, so a chain can be written as a.linkWith(b).linkWith(c). */
    public PlacementCheck linkWith(PlacementCheck next) {
        this.next = next;
        return next;
    }

    /** @return true if this check and every check after it accept the request */
    public abstract boolean check(PlacementRequest request);

    /** Hands the request to the next check; reaching the end of the chain means every check passed. */
    protected boolean checkNext(PlacementRequest request) {
        return next == null || next.check(request);
    }

    /** Stops the request here and logs which check refused it and why. */
    protected boolean reject(PlacementRequest request, String reason) {
        GameLogger.getInstance().log(request.team() + " cannot place a tower: " + reason
                + " (" + getClass().getSimpleName() + ")");
        return false;
    }
}
