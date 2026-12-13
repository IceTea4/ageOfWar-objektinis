package lt.ktu.ageofwar.server;

public class IfExpression implements ConsoleExpression {
    private final ConsoleExpression condition;
    private final ConsoleExpression action;

    public IfExpression(ConsoleExpression condition, ConsoleExpression action) {
        this.condition = condition;
        this.action = action;
    }

    @Override
    public boolean interpret(ConsoleContext context) {
        if (!condition.interpret(context)) {
            context.print("Condition is false, nothing done");
            return false;
        }
        return action.interpret(context);
    }
}
