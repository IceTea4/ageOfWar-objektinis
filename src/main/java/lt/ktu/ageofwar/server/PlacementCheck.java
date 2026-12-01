package lt.ktu.ageofwar.server;

/**
 * Chain of Responsibility - Handler: one rule about where a tower may be placed (R21, R22, R12).
 * Each check either rejects the request or passes it to the next check in the chain;
 * the tower is placed only if the request gets past the last one.
 * {@link Game} only talks to the first check and does not know how many follow.
 * <p>
 * Forwarding by default: passing the request on is done here, in {@link #check}, which is final.
 * A concrete check only says what is wrong ({@link #findProblem}) and cannot forget to call
 * the next check, so the chain cannot be broken by a new check.
 */
public abstract class PlacementCheck {
    private PlacementCheck next;

    /** Links {@code next} after this check and returns it, so a chain can be written as a.linkWith(b).linkWith(c). */
    public PlacementCheck linkWith(PlacementCheck next) {
        this.next = next;
        return next;
    }

    /**
     * Handles the request: rejects it if this check finds a problem, otherwise forwards it to the
     * next check. Reaching the end of the chain means every check passed (the default receiver accepts).
     *
     * @return true if this check and every check after it accept the request
     */
    public final boolean check(PlacementRequest request) {
        String problem = findProblem(request);
        if (problem != null) {
            GameLogger.getInstance().log(request.team() + " cannot place a tower: " + problem
                    + " (" + getClass().getSimpleName() + ")");
            return false;
        }
        return next == null || next.check(request);
    }

    /** @return why this check rejects the request, or null if this check has nothing against it */
    protected abstract String findProblem(PlacementRequest request);
}
