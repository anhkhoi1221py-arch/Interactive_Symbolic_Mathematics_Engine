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
                || type == TokenType.DIVIDE) {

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
}
