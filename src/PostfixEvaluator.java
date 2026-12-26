import java.util.List;
import java.util.Stack;

public class PostfixEvaluator {
    public double evaluate(List<Token> postfix, VariableTable variables) {
        Stack<Double> stack = new Stack<>();
        for (Token token : postfix) {
            TokenType type = token.getType();
            if (type == TokenType.NUMBER) {
                double value = Double.parseDouble(token.getText());
                stack.push(value);
                
            } else if (type == TokenType.VARIABLE) {
                double value = variables.get(token.getText());
                stack.push(value);

            } else if (type == TokenType.NEGATE){
                if (stack.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Missing operand for NEGATE at " + token.getPosition()
                    );
                }
                double value = stack.pop();
                stack.push(-value);    

            } else if (type == TokenType.PLUS
                || type == TokenType.MINUS
                || type == TokenType.MULTIPLY
                || type == TokenType.DIVIDE
                || type == TokenType.POWER) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException(
                        "Missing operand for " + token.getText() 
                        + " at " + token.getPosition()
                    );
                }
                double right = stack.pop();
                double left = stack.pop();
                double result = switch (type) {
                    case PLUS -> left + right;
                    case MINUS -> left - right;
                    case MULTIPLY -> left * right;
                    case POWER -> Math.pow(left, right);
                    case DIVIDE -> {
                        if (right == 0.0) {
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
                stack.push(result);

            } else {
                throw new IllegalArgumentException(
                    "Unsupported token: " + token.getText()
                );
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException(
                "Invalid postfix expression"
            );
        }

        return stack.pop();
    }
}