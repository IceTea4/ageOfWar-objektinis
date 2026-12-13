package lt.ktu.ageofwar.server;

public class AndExpression implements ConsoleExpression {
    private final ConsoleExpression left;
    private final ConsoleExpression right;

    public AndExpression(ConsoleExpression left, ConsoleExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(ConsoleContext context) {
        return left.interpret(context) && right.interpret(context);
    }
}
