import java.util.List;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter an expression: ");
        String expression = scanner.nextLine();
        if (expression.isBlank()) {
            System.out.println("Error: expression must not be empty.");
        } else {
            System.out.println("You entered: " + expression);
        }

        Lexer lexer = new Lexer(expression);
        List<Token> tokens = lexer.tokenize();

        Parser parser = new Parser();
        List<Token> postfix = parser.toPostfix(tokens);
        System.out.print("Postfix: ");

        for (Token token : postfix) {
            System.out.print(token.getText() + " ");
        }
        System.out.println();

        ExpressionTree tree = new ExpressionTree();
        Node root = tree.build(postfix);
        System.out.println("Expression Tree:");
        tree.printTree(root, "", "Root: ");

        scanner.close();
    }
}