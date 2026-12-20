import java.util.List;

public class SimplifierTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final double EPSILON = 1e-9;

    public static void main(String[] args) {

        System.out.println("===== SIMPLIFIER TEST =====");
        System.out.println("\n===== CONSTANT FOLDING =====");

        test("2+3", "5");
        test("10-4", "6");
        test("4*5", "20");
        test("10/2", "5");
        test("2+3*4", "14");
        test("(2+3)*4", "20");
        test("2.5+1.5", "4");
        test("8/4/2", "1");

        System.out.println("\n===== ADDITION AND SUBTRACTION =====");

        test("x+0", "x");
        test("0+x", "x");
        test("x-0", "x");
        test("(x+y)+0", "x + y");

        System.out.println("\n===== MULTIPLICATION AND DIVISION =====");

        test("x*1", "x");
        test("1*x", "x");
        test("x/1", "x");
        test("(x+y)*1", "x + y");

        System.out.println("\n===== NEGATE =====");

        test("-3", "-3");
        test("--3", "3");
        test("--x", "x");
        test("---x", "-x");
        test("-(2+3)", "-5");
        test("-(-x)", "x");

        System.out.println("\n===== NESTED EXPRESSIONS =====");

        test("((x+0)*1)/1", "x");
        test("(x+0)*(2+3)", "x * 5");
        test("(x+0)*(y*1)", "x * y");
        test("(x+0)*(y*1)+(2+3)", "x * y + 5");

        test(
            "((x+0)*(2+3))+((y*1)-(4-4))",
            "x * 5 + y"
        );

        test(
            "(((x+0)*1)+((y-0)*1))/(2+3)",
            "(x + y) / 5"
        );

        System.out.println("\n===== UNCHANGED EXPRESSIONS =====");

        test("x+y", "x + y");
        test("x*y", "x * y");
        test("x-2", "x - 2");
        test("x/2", "x / 2");
        test("x+x", "x + x");
        test("x*x", "x * x");

        System.out.println("\n===== DIVISION BY ZERO =====");

        testDivisionByZero("5/0");
        testDivisionByZero("x/0");
        testDivisionByZero("8/(3-3)");
        testDivisionByZero("x/(2-2)");
        testDivisionByZero("(x+1)/(4-4)");
        testDivisionByZero("0*(1/0)");

        System.out.println("\n===== TEST SUMMARY =====");

        System.out.println("Total: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        if (failed > 0) {
            throw new AssertionError(
                failed + " test(s) failed"
            );
        }
    }

    private static void test(
            String expression,
            String expected) {

        try {

            Lexer lexer = new Lexer(expression);
            List<Token> tokens = lexer.tokenize();

            Parser parser = new Parser();
            List<Token> postfix = parser.toPostfix(tokens);

            ExpressionTree tree = new ExpressionTree();
            Node root = tree.build(postfix);

            Simplifier simplifier = new Simplifier();
            Node simplified = simplifier.simplify(root);

            Node simplifiedAgain =
                simplifier.simplify(simplified);

            String actual = tree.toInfix(simplified);

            int originalNodes = tree.countNodes(root);

            int simplifiedNodes =
                tree.countNodes(simplified);

            int originalHeight = tree.height(root);

            int simplifiedHeight =
                tree.height(simplified);

            boolean expressionCorrect =
                expected.equals(actual);

            boolean valueCorrect =
                checkValue(root, simplified);

            boolean nodeCorrect =
                simplifiedNodes <= originalNodes;

            boolean heightCorrect =
                simplifiedHeight <= originalHeight;

            boolean idempotent =
                sameTree(simplified, simplifiedAgain);

            if (expressionCorrect
                    && valueCorrect
                    && nodeCorrect
                    && heightCorrect
                    && idempotent) {

                System.out.println(
                    "[PASS] " + expression
                    + " -> " + actual
                );

                passed++;

            } else {

                System.out.println(
                    "[FAIL] " + expression
                );

                System.out.println(
                    "Expected: " + expected
                );

                System.out.println(
                    "Actual: " + actual
                );

                System.out.println(
                    "Value Preservation: " + valueCorrect
                );

                System.out.println(
                    "Nodes: " + originalNodes
                    + " -> " + simplifiedNodes
                );

                System.out.println(
                    "Height: " + originalHeight
                    + " -> " + simplifiedHeight
                );

                System.out.println(
                    "Idempotence: " + idempotent
                );

                failed++;
            }

        } catch (RuntimeException ex) {

            System.out.println(
                "[FAIL] " + expression
                + " - " + ex.getMessage()
            );

            failed++;
        }
    }

    private static boolean checkValue(
            Node original,
            Node simplified) {

        Evaluator evaluator = new Evaluator();

        double[][] testValues = {
            {2, 5},
            {4, 3},
            {0, 0},
            {-2, 6},
            {1.5, 2.5}
        };

        for (double[] values : testValues) {

            VariableTable variables = new VariableTable();

            variables.set("x", values[0]);
            variables.set("y", values[1]);

            double originalResult =
                evaluator.evaluate(original, variables);

            double simplifiedResult =
                evaluator.evaluate(simplified, variables);

            if (!Double.isFinite(originalResult)
                    || !Double.isFinite(simplifiedResult)
                    || Math.abs(
                        originalResult - simplifiedResult
                    ) > EPSILON) {

                System.out.println(
                    "Value mismatch at x = " + values[0]
                    + ", y = " + values[1]
                );

                return false;
            }
        }

        return true;
    }

    private static boolean sameTree(Node a, Node b) {

        if (a == null && b == null) {
            return true;
        }

        if (a == null || b == null) {
            return false;
        }

        if (a.getToken().getType()
                != b.getToken().getType()) {

            return false;
        }

        if (!a.getToken().getText().equals(
                b.getToken().getText())) {

            return false;
        }

        return sameTree(a.getLeft(), b.getLeft())
            && sameTree(a.getRight(), b.getRight());
    }

    private static void testDivisionByZero(
            String expression) {

        try {

            Lexer lexer = new Lexer(expression);
            List<Token> tokens = lexer.tokenize();

            Parser parser = new Parser();
            List<Token> postfix = parser.toPostfix(tokens);

            ExpressionTree tree = new ExpressionTree();
            Node root = tree.build(postfix);

            Simplifier simplifier = new Simplifier();

            simplifier.simplify(root);

            System.out.println(
                "[FAIL] " + expression
                + " - Expected division by zero"
            );

            failed++;

        } catch (ArithmeticException ex) {

            if (ex.getMessage() != null
                    && ex.getMessage().startsWith(
                        "Division by zero"
                    )) {

                System.out.println(
                    "[PASS] " + expression
                    + " - " + ex.getMessage()
                );

                passed++;

            } else {

                System.out.println(
                    "[FAIL] " + expression
                    + " - " + ex.getMessage()
                );

                failed++;
            }

        } catch (RuntimeException ex) {

            System.out.println(
                "[FAIL] " + expression
                + " - Unexpected exception: "
                + ex.getClass().getSimpleName()
            );

            failed++;
        }
    }
}