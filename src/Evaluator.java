public class Evaluator {
    public double evaluate(Node node, VariableTable variables) {
        Token token = node.getToken();
        TokenType type = token.getType();

        if (type == TokenType.NUMBER) {
            return Double.parseDouble(token.getText());
        }

        if (type == TokenType.VARIABLE) {
            return variables.get(token.getText());
        }
        
        if (type == TokenType.NEGATE) {
            double right = evaluate(node.getRight(), variables);
            return -right;
        }

        if (type == TokenType.PLUS
            || type == TokenType.MINUS
            || type == TokenType.MULTIPLY
            || type == TokenType.DIVIDE
            || type == TokenType.POWER) {

            double left = evaluate(node.getLeft(), variables);
            double right = evaluate(node.getRight(), variables);

            return switch (type) {
                case PLUS -> left + right;
                case MINUS -> left - right;
                case MULTIPLY -> left * right;
                case POWER -> Math.pow(left, right);
                case DIVIDE -> {
                    if (right == 0) {
                        throw new ArithmeticException(
                            "Division by zero at " + token.getPosition()
                        );
                    }
                    yield left / right;
                }
                default -> throw new IllegalArgumentException(
                    "Unsupported operator: " + token.getText()
                );
            };        
        }

        throw new IllegalArgumentException(
            "Unsupported token: " + token.getText()
        );
    }
}

