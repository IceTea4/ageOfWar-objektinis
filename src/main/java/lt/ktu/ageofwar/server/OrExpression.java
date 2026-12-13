package lt.ktu.ageofwar.server;

public class OrExpression implements ConsoleExpression {
    private final ConsoleExpression left;
    private final ConsoleExpression right;

    public OrExpression(ConsoleExpression left, ConsoleExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(ConsoleContext context) {
        return left.interpret(context) || right.interpret(context);
    }
}
