import java.util.List;

public class PowerTest {

    public static void main(String[] args) {

        System.out.println("===== POWER TEST =====");

        check("2^3^2", 512);
        check("(2^3)^2", 64);
        check("-2^2", -4);
        check("(-2)^2", 4);
        check("2^-3", 0.125);
        check("2^-2^2", 0.0625);
        check("(-2)^x", 4);
        check("2*3^2", 18);

        check("((x+2)^3)*(y-(3+x))-5", -133);

        System.out.println("===== ALL TESTS PASSED =====");
    }

    private static void check(String input, double expected) {

        VariableTable variables = new VariableTable();
        variables.set("x", 2);
        variables.set("y", 3);

        Lexer lexer = new Lexer(input);
        List<Token> tokens = lexer.tokenize();

        Parser parser = new Parser();
        List<Token> postfix = parser.toPostfix(tokens);

        ExpressionTree tree = new ExpressionTree();
        Node root = tree.build(postfix);

        Evaluator evaluator = new Evaluator();

        PostfixEvaluator postfixEvaluator =
            new PostfixEvaluator();

        double postfixResult =
            postfixEvaluator.evaluate(postfix, variables);

        if (postfixResult != expected) {
            throw new AssertionError(
                "Postfix failed: " + input
            );
        }

        Simplifier simplifier = new Simplifier();
        Node simplified = simplifier.simplify(root);

        for (Node node : List.of(root, simplified)) {

            String text = tree.toInfix(node);

            Node parsed = tree.build(
                parser.toPostfix(
                    new Lexer(text).tokenize()
                )
            );

            if (evaluator.evaluate(node, variables) != expected
                || evaluator.evaluate(parsed, variables) != expected) {

                throw new AssertionError(
                    "Evaluation failed: " + text
                );
            }
        }

        System.out.println(
            "[PASS] " + input + " = " + expected
        );
    }
}