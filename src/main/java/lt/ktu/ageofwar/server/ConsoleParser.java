package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.SoldierType;
import lt.ktu.ageofwar.common.Team;
import lt.ktu.ageofwar.common.TowerType;

import java.util.List;
import java.util.Locale;

public class ConsoleParser {
    private List<String> tokens;
    private int position;

    public ConsoleExpression parse(String line) {
        tokens = List.of(line.trim().split("\\s+"));
        position = 0;
        if (line.isBlank()) {
            throw new IllegalArgumentException("empty command");
        }
        ConsoleExpression expression = parseStatement();
        if (position < tokens.size()) {
            throw new IllegalArgumentException("unexpected '" + tokens.get(position) + "'");
        }
        return expression;
    }

    private ConsoleExpression parseStatement() {
        if (accept("if")) {
            ConsoleExpression condition = parseOr();
            expect("then");
            return new IfExpression(condition, parseOr());
        }
        return parseOr();
    }

    private ConsoleExpression parseOr() {
        ConsoleExpression left = parseAnd();
        while (accept("or")) {
            left = new OrExpression(left, parseAnd());
        }
        return left;
    }

    private ConsoleExpression parseAnd() {
        ConsoleExpression left = parseSingle();
        while (accept("and")) {
            left = new AndExpression(left, parseSingle());
        }
        return left;
    }

    private ConsoleExpression parseSingle() {
        String word = nextWord();
        return switch (word) {
            case "buy" -> new BuyExpression(nextTeam(), nextEnum(SoldierType.class));
            case "build" -> new BuildExpression(nextTeam(), nextEnum(TowerType.class), nextDouble(), nextDouble());
            case "gold", "castle", "soldiers", "towers" ->
                    new CompareExpression(word, nextTeam(), nextOperator(), nextInt(0, Integer.MAX_VALUE));
            default -> throw new IllegalArgumentException("unknown command '" + word + "'");
        };
    }

    private boolean accept(String keyword) {
        if (position < tokens.size() && tokens.get(position).equalsIgnoreCase(keyword)) {
            position++;
            return true;
        }
        return false;
    }

    private void expect(String keyword) {
        if (!accept(keyword)) {
            throw new IllegalArgumentException("expected '" + keyword + "'");
        }
    }

    private String nextToken(String expected) {
        if (position >= tokens.size()) {
            throw new IllegalArgumentException("expected " + expected + " at the end");
        }
        return tokens.get(position++);
    }

    private String nextWord() {
        return nextToken("a command").toLowerCase(Locale.ROOT);
    }

    private Team nextTeam() {
        return nextEnum(Team.class);
    }

    private <E extends Enum<E>> E nextEnum(Class<E> type) {
        String token = nextToken(type.getSimpleName());
        for (E value : type.getEnumConstants()) {
            if (value.name().equalsIgnoreCase(token)) {
                return value;
            }
        }
        throw new IllegalArgumentException("'" + token + "' is not a " + type.getSimpleName());
    }

    private int nextInt(int min, int max) {
        String token = nextToken("a number");
        try {
            int value = Integer.parseInt(token);
            if (value < min || value > max) {
                throw new IllegalArgumentException(token + " must be between " + min + " and " + max);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + token + "' is not a whole number");
        }
    }

    private double nextDouble() {
        String token = nextToken("a coordinate");
        try {
            return Double.parseDouble(token);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + token + "' is not a number");
        }
    }

    private String nextOperator() {
        String token = nextToken("<, > or =");
        if (!token.equals("<") && !token.equals(">") && !token.equals("=")) {
            throw new IllegalArgumentException("expected <, > or = but got '" + token + "'");
        }
        return token;
    }
}
