import java.util.List;

public class EngineTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final double EPSILON = 1e-9;

    public static void main(String[] args) {

        VariableTable variables = new VariableTable();

        variables.set("x", 2);
        variables.set("y", 5);

        System.out.println("===== ENGINE TEST =====");

        test("2+3", 5, variables);
        test("8-3", 5, variables);
        test("4*5", 20, variables);
        test("10/2", 5, variables);

        test("2+3*4", 14, variables);
        test("(2+3)*4", 20, variables);
        test("8/4/2", 1, variables);
        test("8-(3-2)", 7, variables);

        test("2.5+1.5", 4, variables);
        test("0.1+0.2", 0.3, variables);

        test("x+y", 7, variables);
        test("x+x*y", 12, variables);
        test("(x+y)*2", 14, variables);
        test("x*x+y*y", 29, variables);

        test("-3", -3, variables);
        test("--3", 3, variables);
        test("2*-3", -6, variables);
        test("-(x+y)", -7, variables);
        test("5--3", 8, variables);

        test("((2+3)*4)-(8/2)", 16, variables);

        System.out.println("\n===== ERROR TEST =====");

        testError("2+*3", IllegalArgumentException.class, variables);
        testError("(2+3", IllegalArgumentException.class, variables);
        testError("2+3)", IllegalArgumentException.class, variables);
        testError("2 3", IllegalArgumentException.class, variables);
        testError("()", IllegalArgumentException.class, variables);
        testError("x@2", IllegalArgumentException.class, variables);
        testError("12.", IllegalArgumentException.class, variables);
        testError("12.5.6", IllegalArgumentException.class, variables);
        testError("z+1", IllegalArgumentException.class, variables);
        testError("8/(3-3)", ArithmeticException.class, variables);

        System.out.println("\n===== POSTFIX ERROR TEST =====");

        testPostfixError(
            "8 0 /",
            List.of(
                new Token(TokenType.NUMBER, "8", 0),
                new Token(TokenType.NUMBER, "0", 2),
                new Token(TokenType.DIVIDE, "/", 4)
            ),
            ArithmeticException.class,
            "Division by zero at 4",
            variables
        );

        testPostfixError(
            "z 1 +",
            List.of(
                new Token(TokenType.VARIABLE, "z", 0),
                new Token(TokenType.NUMBER, "1", 2),
                new Token(TokenType.PLUS, "+", 4)
            ),
            IllegalArgumentException.class,
            "Undefined variable: z",
            variables
        );

        testPostfixError(
            "2 +",
            List.of(
                new Token(TokenType.NUMBER, "2", 0),
                new Token(TokenType.PLUS, "+", 2)
            ),
            IllegalArgumentException.class,
            "Missing operand for + at 2",
            variables
        );

        testPostfixError(
            "NEGATE",
            List.of(
                new Token(TokenType.NEGATE, "NEGATE", 0)
            ),
            IllegalArgumentException.class,
            "Missing operand for NEGATE at 0",
            variables
        );

        testPostfixError(
            "2 3",
            List.of(
                new Token(TokenType.NUMBER, "2", 0),
                new Token(TokenType.NUMBER, "3", 2)
            ),
            IllegalArgumentException.class,
            "Invalid postfix expression",
            variables
        );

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
            double expected,
            VariableTable variables) {

        try {

            Lexer lexer = new Lexer(expression);
            List<Token> tokens = lexer.tokenize();

            Parser parser = new Parser();
            List<Token> postfix = parser.toPostfix(tokens);

            ExpressionTree tree = new ExpressionTree();
            Node root = tree.build(postfix);

            Evaluator evaluator = new Evaluator();

            double recursiveResult =
                evaluator.evaluate(root, variables);

            PostfixEvaluator postfixEvaluator =
                new PostfixEvaluator();

            double postfixResult =
                postfixEvaluator.evaluate(postfix, variables);

            boolean recursiveCorrect =
                Math.abs(recursiveResult - expected) < EPSILON;

            boolean postfixCorrect =
                Math.abs(postfixResult - expected) < EPSILON;

            if (recursiveCorrect && postfixCorrect) {

                System.out.println(
                    "[PASS] " + expression
                    + " = " + expected
                );

                passed++;

            } else {

                System.out.println("[FAIL] " + expression);

                System.out.println(
                    "Expected: " + expected
                );

                System.out.println(
                    "Recursive: " + recursiveResult
                );

                System.out.println(
                    "Postfix: " + postfixResult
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

    private static void testError(
            String expression,
            Class<? extends RuntimeException> expectedError,
            VariableTable variables) {

        try {

            Lexer lexer = new Lexer(expression);
            List<Token> tokens = lexer.tokenize();

            Parser parser = new Parser();
            List<Token> postfix = parser.toPostfix(tokens);

            ExpressionTree tree = new ExpressionTree();
            Node root = tree.build(postfix);

            Evaluator evaluator = new Evaluator();

            evaluator.evaluate(root, variables);

            System.out.println(
                "[FAIL] " + expression
                + " - Expected an exception"
            );

            failed++;

        } catch (RuntimeException ex) {

            if (expectedError.isInstance(ex)) {

                System.out.println(
                    "[PASS] " + expression
                    + " - " + ex.getMessage()
                );

                passed++;

            } else {

                System.out.println(
                    "[FAIL] " + expression
                    + " - Unexpected exception: "
                    + ex.getClass().getSimpleName()
                );

                failed++;
            }
        }
    }

    private static void testPostfixError(
            String expression,
            List<Token> postfix,
            Class<? extends RuntimeException> expectedError,
            String expectedMessage,
            VariableTable variables) {

        try {

            PostfixEvaluator evaluator =
                new PostfixEvaluator();

            evaluator.evaluate(postfix, variables);

            System.out.println(
                "[FAIL] " + expression
                + " - Expected an exception"
            );

            failed++;

        } catch (RuntimeException ex) {

            boolean correctType =
                expectedError.isInstance(ex);

            boolean correctMessage =
                expectedMessage.equals(ex.getMessage());

            if (correctType && correctMessage) {

                System.out.println(
                    "[PASS] " + expression
                    + " - " + ex.getMessage()
                );

                passed++;

            } else {

                System.out.println(
                    "[FAIL] " + expression
                );

                System.out.println(
                    "Expected: "
                    + expectedError.getSimpleName()
                    + " - " + expectedMessage
                );

                System.out.println(
                    "Actual: "
                    + ex.getClass().getSimpleName()
                    + " - " + ex.getMessage()
                );

                failed++;
            }
        }
    }
}