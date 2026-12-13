package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

/**
 * Implements the same {@link ICommand} interface as the real command and wraps exactly one of
 * them, so {@link GameFacade} cannot tell the two apart: it executes the proxy, keeps the proxy in
 * the undo history and undoes the proxy. Before a command may touch the game it has to pass
 * {@link CommandPolicy} (at most one command per team per tick). That rule belongs to neither the
 * Game nor the concrete commands, and checking it here stops a flood before it ever reaches the
 * placement checks, the tower builders or the logger.
 */
public final class CommandAccessProxy implements ICommand {
    private final ICommand subject;
    private final CommandPolicy policy;

    public CommandAccessProxy(ICommand subject, CommandPolicy policy) {
        if (subject == null || policy == null) {
            throw new IllegalArgumentException("A proxy needs a subject and a policy");
        }
        this.subject = subject;
        this.policy = policy;
    }

    @Override
    public boolean execute(Game game, Team team) {
        return policy.allows(team) && subject.execute(game, team);
    }

    @Override
    public boolean isUndoable() {
        return subject.isUndoable();
    }

    @Override
    public boolean undo(Game game, Team team) {
        return subject.undo(game, team);
    }
}
