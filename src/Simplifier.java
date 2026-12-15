public class Simplifier {
    private final Evaluator evaluator = new Evaluator();
    private final VariableTable noVariables = new VariableTable();

    public Node simplify(Node node) {
        Token token = node.getToken();
        TokenType type = token.getType();

        if (type == TokenType.NUMBER || type == TokenType.VARIABLE) {
            return node;
        }

        if (type == TokenType.NEGATE) {
            Node right = simplify(node.getRight());
            if (isNumber(right)) {
                return number(-value(right), token);
            }
            if (right.getToken().getType() == TokenType.NEGATE) {
                return right.getRight();
            }
            return right == node.getRight() ? node : new Node(token, null, right);
        }

        Node left = simplify(node.getLeft());
        Node right = simplify(node.getRight());

        if (type == TokenType.DIVIDE && isZero(right)) {
            throw new ArithmeticException("Division by zero at " + token.getPosition());
        }

        Node current = node;
        if (left != node.getLeft() || right != node.getRight()) {
            current = new Node(token, left, right);
        }

        if (isNumber(left) && isNumber(right)) {
            return number(evaluator.evaluate(current, noVariables), token);
        }

        if (type == TokenType.PLUS && isZero(left)) return right;
        if ((type == TokenType.PLUS || type == TokenType.MINUS) && isZero(right)) return left;
        if (type == TokenType.MULTIPLY && isOne(left)) return right;
        if ((type == TokenType.MULTIPLY || type == TokenType.DIVIDE) && isOne(right)) return left;

        return current;
    }

    private boolean isNumber(Node node) {
        return node.getToken().getType() == TokenType.NUMBER;
    }

    private double value(Node node) {
        return Double.parseDouble(node.getToken().getText());
    }

    private boolean isZero(Node node) {
        return isNumber(node) && value(node) == 0.0;
    }

    private boolean isOne(Node node) {
        return isNumber(node) && value(node) == 1.0;
    }

    private Node number(double value, Token source) {
        Token token = new Token(TokenType.NUMBER, Double.toString(value), source.getPosition());
        return new Node(token, null, null);
    }
}
