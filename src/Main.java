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

        Simplifier simplifier = new Simplifier();
        Node simplified = simplifier.simplify(root);
        System.out.println("Simplified Tree :");
        tree.printTree(simplified, "", "Root: ");

        System.out.println("Original Expression: " + tree.toInfix(root));
        System.out.println("Simplified Expression: " + tree.toInfix(simplified));
        System.out.println();

        int originalNodes = tree.countNodes(root);
        int simplifiedNodes = tree.countNodes(simplified);

        int originalHeight = tree.height(root);
        int simplifiedHeight = tree.height(simplified);

        System.out.println("Tree Statistics:");
        System.out.println("Original Nodes: " + originalNodes);
        System.out.println("Simplified Nodes: " + simplifiedNodes);
        System.out.println("Original Height: " + originalHeight);
        System.out.println("Simplified Height: " + simplifiedHeight);
        System.out.println();

        VariableTable variables = new VariableTable();
        for (Token token : tokens) {
            if (token.getType() == TokenType.VARIABLE) {
                String name = token.getText();
                if (!variables.contains(name)) {
                    System.out.print("Enter value for " + name + ": ");
                    double value = Double.parseDouble(scanner.nextLine());
                    variables.set(name, value);
                }
            }
        }
        PostfixEvaluator postfixEvaluator = new PostfixEvaluator();
        double postfixResult = postfixEvaluator.evaluate(postfix, variables);

        Evaluator evaluator = new Evaluator();
        double recursiveResult = evaluator.evaluate(root, variables);

        double simplifiedResult = evaluator.evaluate(simplified, variables);
        System.out.println("Simplified Result: " + simplifiedResult);

        System.out.println("Recursive Result: " + recursiveResult);
        System.out.println("Postfix Result: " + postfixResult);

        scanner.close();
    }
}