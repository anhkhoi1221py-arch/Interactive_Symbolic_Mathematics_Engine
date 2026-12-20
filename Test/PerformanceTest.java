import java.util.List;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Supplier;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

public class PerformanceTest {
    private static final int WARMUP = 100;
    private static final int ITERATIONS = 100;
    private static final int ROUNDS = 7;
    private static final double EPSILON = 1e-9;
    @SuppressWarnings("unused")
    private static volatile Object sink;

    public static void main(String[] args)
            throws IOException {

        int[] sizes = {
            10, 50, 100, 250, 500, 1000
        };

        Path directory = Path.of("results");

        Files.createDirectories(directory);

        Path file = directory.resolve("performance.csv");

        System.out.println(
            "===== PERFORMANCE TEST ====="
        );

        System.out.println(
            "Warm-up: " + WARMUP
        );

        System.out.println(
            "Iterations per round: " + ITERATIONS
        );

        System.out.println(
            "Rounds: " + ROUNDS
        );

        System.out.println(
            "Time unit: microseconds"
        );

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(file))) {

            writer.println(
                "InputSize,"
                + "TokenCount,"
                + "Lexer_us,"
                + "Parser_us,"
                + "BuildTree_us,"
                + "Recursive_us,"
                + "Postfix_us,"
                + "Simplification_us,"
                + "SimplifiedEvaluation_us,"
                + "OriginalNodes,"
                + "SimplifiedNodes,"
                + "NodeReductionPercent,"
                + "OriginalHeight,"
                + "SimplifiedHeight,"
                + "HeightReductionPercent,"
                + "Speedup"
            );

            for (int size : sizes) {
                runTest(size, writer);
            }

            if (writer.checkError()) {
                throw new IOException(
                    "Failed to write CSV file"
                );
            }
        }

        System.out.println(
            "\n===== PERFORMANCE TEST COMPLETED ====="
        );

        System.out.println(
            "CSV saved to: " + file.toAbsolutePath()
        );
    }

    private static void runTest(
            int size,
            PrintWriter writer) {

        String expression = generateExpression(size);

        VariableTable variables = new VariableTable();

        variables.set("x", 2.0);

        Parser parser = new Parser();

        ExpressionTree tree = new ExpressionTree();

        Evaluator evaluator = new Evaluator();

        PostfixEvaluator postfixEvaluator =
            new PostfixEvaluator();

        Simplifier simplifier = new Simplifier();

        List<Token> tokens =
            new Lexer(expression).tokenize();

        List<Token> postfix =
            parser.toPostfix(tokens);

        Node root = tree.build(postfix);

        Node simplified = simplifier.simplify(root);

        double recursiveResult =
            evaluator.evaluate(root, variables);

        double postfixResult =
            postfixEvaluator.evaluate(postfix, variables);

        double simplifiedResult =
            evaluator.evaluate(simplified, variables);

        double expected = size;

        if (!isCorrect(recursiveResult, expected)
                || !isCorrect(postfixResult, expected)
                || !isCorrect(simplifiedResult, expected)) {

            throw new AssertionError(
                "Incorrect result for input size " + size
            );
        }

        double lexerTime = measure(() ->
            new Lexer(expression).tokenize()
        );

        double parserTime = measure(() ->
            parser.toPostfix(tokens)
        );

        double buildTime = measure(() ->
            tree.build(postfix)
        );

        double recursiveTime = measure(() ->
            evaluator.evaluate(root, variables)
        );

        double postfixTime = measure(() ->
            postfixEvaluator.evaluate(postfix, variables)
        );

        double simplifyTime = measure(() ->
            simplifier.simplify(root)
        );

        double simplifiedTime = measure(() ->
            evaluator.evaluate(simplified, variables)
        );

        int originalNodes = tree.countNodes(root);

        int simplifiedNodes =
            tree.countNodes(simplified);

        int originalHeight = tree.height(root);

        int simplifiedHeight =
            tree.height(simplified);

        double nodeReduction = reduction(
            originalNodes, simplifiedNodes
        );

        double heightReduction = reduction(
            originalHeight, simplifiedHeight
        );

        double speedup = simplifiedTime > 0
            ? recursiveTime / simplifiedTime
            : Double.NaN;

        System.out.println(
            "\n======================================"
        );

        System.out.println(
            "Input size: " + size
        );

        System.out.println(
            "Token count: " + tokens.size()
        );

        System.out.println(
            "Result: " + recursiveResult
        );

        System.out.println(
            "Correctness: PASS"
        );

        System.out.println(
            "\n--- Execution Time ---"
        );

        System.out.printf(
            Locale.US,
            "Lexer:                 %.4f us%n",
            lexerTime
        );

        System.out.printf(
            Locale.US,
            "Parser:                %.4f us%n",
            parserTime
        );

        System.out.printf(
            Locale.US,
            "Build Tree:            %.4f us%n",
            buildTime
        );

        System.out.printf(
            Locale.US,
            "Recursive Evaluation:  %.4f us%n",
            recursiveTime
        );

        System.out.printf(
            Locale.US,
            "Postfix Evaluation:    %.4f us%n",
            postfixTime
        );

        System.out.printf(
            Locale.US,
            "Simplification:        %.4f us%n",
            simplifyTime
        );

        System.out.printf(
            Locale.US,
            "Simplified Evaluation: %.4f us%n",
            simplifiedTime
        );

        System.out.println(
            "\n--- Tree Statistics ---"
        );

        System.out.println(
            "Original Nodes: " + originalNodes
        );

        System.out.println(
            "Simplified Nodes: " + simplifiedNodes
        );

        System.out.printf(
            Locale.US,
            "Node Reduction: %.2f%%%n",
            nodeReduction
        );

        System.out.println(
            "Original Height: " + originalHeight
        );

        System.out.println(
            "Simplified Height: " + simplifiedHeight
        );

        System.out.printf(
            Locale.US,
            "Height Reduction: %.2f%%%n",
            heightReduction
        );

        System.out.printf(
            Locale.US,
            "Evaluation Speedup: %.2fx%n",
            speedup
        );

        writer.printf(
            Locale.US,
            "%d,%d,%.6f,%.6f,%.6f,%.6f,%.6f,"
            + "%.6f,%.6f,%d,%d,%.4f,%d,%d,%.4f,%.4f%n",

            size,
            tokens.size(),
            lexerTime,
            parserTime,
            buildTime,
            recursiveTime,
            postfixTime,
            simplifyTime,
            simplifiedTime,
            originalNodes,
            simplifiedNodes,
            nodeReduction,
            originalHeight,
            simplifiedHeight,
            heightReduction,
            speedup
        );
    }

    private static String generateExpression(int size) {

        if (size < 2 || size % 2 != 0) {
            throw new IllegalArgumentException(
                "Input size must be positive and even"
            );
        }

        return buildExpression(size / 2);
    }

    private static String buildExpression(int terms) {

        if (terms == 1) {
            return "(x+0)";
        }

        int leftTerms = terms / 2;

        int rightTerms = terms - leftTerms;

        String left = buildExpression(leftTerms);

        String right = buildExpression(rightTerms);

        return "(" + left + "+" + right + ")";
    }

    private static double measure(Supplier<?> operation) {

        for (int i = 0; i < WARMUP; i++) {
            sink = operation.get();
        }

        double[] times = new double[ROUNDS];

        for (int round = 0; round < ROUNDS; round++) {

            long start = System.nanoTime();

            for (int i = 0; i < ITERATIONS; i++) {
                sink = operation.get();
            }

            long end = System.nanoTime();

            times[round] =
                (end - start) / (ITERATIONS * 1000.0);
        }

        Arrays.sort(times);

        return times[ROUNDS / 2];
    }

    private static double reduction(
            int original,
            int simplified) {

        if (original == 0) {
            return 0.0;
        }

        return (original - simplified)
                * 100.0 / original;
    }

    private static boolean isCorrect(
            double actual,
            double expected) {

        return Double.isFinite(actual)
            && Math.abs(actual - expected) < EPSILON;
    }
}