import java.util.Stack;
import java.util.List;

public class ExpressionTree {
    public Node build(List<Token> postfix) {
        Stack<Node> stack = new Stack<>();

        for (Token token : postfix) {
            TokenType type = token.getType();

            if (type == TokenType.NUMBER || type == TokenType.VARIABLE) {
                Node leaf = new Node(token, null, null);
                stack.push(leaf);

            } else if (type == TokenType.PLUS
                || type == TokenType.MINUS
                || type == TokenType.MULTIPLY
                || type == TokenType.DIVIDE
                || type == TokenType.POWER) {

                if (stack.size() < 2) {
                    throw new IllegalArgumentException(
                        "Not enough operands for ' " + token.getText() 
                        + "' at" + token.getPosition()
                    );
                }

                Node right = stack.pop();
                Node left = stack.pop();

                Node parent = new Node(token, left, right);
                stack.push(parent);

            }else if (type == TokenType.NEGATE){
                if (stack.isEmpty()){
                    throw new IllegalArgumentException(
                        "Not enough operands for NEGATE at " + token.getPosition()
                    );
                }
                Node right = stack.pop();
                Node parent = new Node(token, null, right);
                stack.push(parent);

            }else {
                throw new IllegalArgumentException(
                    "Unexpected token '" + token.getText() 
                    + "' in postfix at " + token.getPosition()
                );
            }    
        }
        if (stack.size() != 1) {
            throw new IllegalArgumentException(
                "Expected exactly one expression tree"
            );
        }
        return stack.pop();
    }

    public void printTree(Node node, String indent, String label){
        if (node == null) {
            return;
        }
        System.out.println(indent + label + node.getToken().getText());
        
        printTree(node.getLeft(), indent + "  ", "L: ");
        printTree(node.getRight(), indent + "  ", "R: ");
    }

    private int priority (TokenType type) {
        return switch (type) {
            case PLUS, MINUS -> 1;
            case MULTIPLY, DIVIDE -> 2;
            case NEGATE -> 3;
            case POWER -> 4;
            default -> 5;
        };
    }
    
    public String toInfix(Node node) {
        return toInfix(node, 0, false);
    }

    private String toInfix(Node node, int parentPriority, boolean isRight) {
        Token token = node.getToken();
        TokenType type = token.getType();

        if (type == TokenType.VARIABLE) {
            return token.getText();
        }

        if (type == TokenType.NUMBER) {
            String text = token.getText();

            if (text.endsWith(".0")) {
                text = text.substring(0, text.length() - 2);
            }

            if (!isRight
                && parentPriority == priority(TokenType.POWER)
                && text.startsWith("-")){
                    return "(" + text + ")";
            }
            return text;
        }

        int currentPriority = priority(type);
        String expression;

        if (type == TokenType.NEGATE) {
            String right = toInfix(node.getRight(), currentPriority, true);
            expression = "-" + right;
        } else {
            String left = toInfix(node.getLeft(), currentPriority, false);
            String right = toInfix(node.getRight(), currentPriority, true);
            expression = left + " " + token.getText() + " " + right;
        }

        if (currentPriority < parentPriority 
            || (currentPriority == parentPriority 
                && (type == TokenType.POWER ? !isRight : isRight)
                && type != TokenType.NEGATE)) {
            return "(" + expression + ")";
        }
        return expression;
    }

    public int countNodes(Node node) {
        if (node == null) {
            return 0;
        }
        int leftCount = countNodes(node.getLeft());
        int rightCount = countNodes(node.getRight());
        return 1 + leftCount + rightCount;
    }

    public int height(Node node) {
        if (node == null) {
            return 0;
        }
        int leftHeight = height(node.getLeft());
        int rightHeight = height(node.getRight());
        return 1 + Math.max(leftHeight, rightHeight);
    }
}
