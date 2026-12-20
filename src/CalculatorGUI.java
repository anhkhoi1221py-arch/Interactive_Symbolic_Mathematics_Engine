import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.StringJoiner;

public class CalculatorGUI extends JFrame {

    private final JTextField input = new JTextField(28);
    private final JTextArea output = new JTextArea(12, 48);
    private final JLabel nodes = new JLabel();
    private final JLabel height = new JLabel();
    private final TreePanel originalTreePanel = new TreePanel();
    private final TreePanel simplifiedTreePanel = new TreePanel();

    public CalculatorGUI() {
        super("Interactive Symbolic Mathematics Engine");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel page = new JPanel(new BorderLayout(12, 12));

        page.setBorder(
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );

        page.add(createInputPanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 12));
        centerPanel.add(createResultPanel());
        centerPanel.add(createTreePanel());

        page.add(centerPanel, BorderLayout.CENTER);
        page.add(createStatisticsPanel(), BorderLayout.SOUTH);

        setContentPane(page);

        clearResults();
        
        setSize(1100,800);
        setLocationRelativeTo(null);
    }

    private JPanel createInputPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 0));

        JButton calculate = new JButton("Calculate");
        JButton clear = new JButton("Clear");

        JPanel buttons = new JPanel(
            new GridLayout(1, 2, 6, 0)
        );

        buttons.add(calculate);
        buttons.add(clear);

        panel.add(
            new JLabel("Expression:"),
            BorderLayout.WEST
        );

        panel.add(input, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.EAST);

        calculate.addActionListener(e -> calculateExpression());
        input.addActionListener(e -> calculateExpression());

        clear.addActionListener(e -> {
            input.setText("");
            clearResults();
            input.requestFocusInWindow();
        });

        return panel;
    }

    private JPanel createResultPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBorder(
            BorderFactory.createTitledBorder("Results")
        );

        output.setEditable(false);

        output.setLineWrap(true);
        output.setWrapStyleWord(true);

        output.setFont(
            new Font(Font.MONOSPACED, Font.PLAIN, 15)
        );

        output.setMargin(
            new Insets(10, 10, 10, 10)
        );

        panel.add(
            new JScrollPane(output),
            BorderLayout.CENTER
        );

        return panel;
    }

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(
            new GridLayout(2, 1, 0, 6)
        );

        panel.setBorder(
            BorderFactory.createTitledBorder(
                "Tree Statistics (Original -> Simplified)"
            )
        );

        panel.add(nodes);
        panel.add(height);

        return panel;
    }

    private JPanel createTreePanel() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));

        JScrollPane originalScroll = new JScrollPane(originalTreePanel);
        originalScroll.setBorder(
            BorderFactory.createTitledBorder("Original Tree")
        );

        JScrollPane simplifiedScroll = new JScrollPane(simplifiedTreePanel);
        simplifiedScroll.setBorder(
            BorderFactory.createTitledBorder("Simplified Tree")
        );

        panel.add(originalScroll);
        panel.add(simplifiedScroll);

        return panel;
    }

    private void clearResults() {

        output.setText("");

        nodes.setText("Nodes: -");
        height.setText("Height: -");

        originalTreePanel.clearTree();
        simplifiedTreePanel.clearTree();
    }

    private void calculateExpression() {

        clearResults();

        String expression = input.getText();

        if (expression.isBlank()) {
            showError("Please enter an expression.");
            input.requestFocusInWindow();
            return;
        }

        try {

            List<Token> tokens =
                new Lexer(expression).tokenize();

            List<Token> postfix =
                new Parser().toPostfix(tokens);

            ExpressionTree tree = new ExpressionTree();

            Node root = tree.build(postfix);

            Node simplified =
                new Simplifier().simplify(root);

            VariableTable variables = readVariables(tokens);

            if (variables == null) {
                return;
            }

            Evaluator evaluator = new Evaluator();

            double original =
                evaluator.evaluate(root, variables);

            double reduced =
                evaluator.evaluate(simplified, variables);

            double fromStack =
                new PostfixEvaluator().evaluate(
                    postfix, variables
                );
                originalTreePanel.setTree(root);
                simplifiedTreePanel.setTree(simplified);

            StringJoiner text = new StringJoiner(" ");

            for (Token token : postfix) {
                text.add(token.getText());
            }

            output.setText(
                "Original Expression:   "
                    + tree.toInfix(root) + "\n"

                + "Postfix Expression:    "
                    + text + "\n"

                + "Simplified Expression: "
                    + tree.toInfix(simplified) + "\n\n"

                + "Recursive Result:      "
                    + original + "\n"

                + "Postfix Result:        "
                    + fromStack + "\n"

                + "Simplified Result:     "
                    + reduced
            );

            output.setCaretPosition(0);
            nodes.setText(
                "Nodes: "
                + tree.countNodes(root)
                + " -> "
                + tree.countNodes(simplified)
            );

            height.setText(
                "Height: "
                + tree.height(root)
                + " -> "
                + tree.height(simplified)
            );

        } catch (IllegalArgumentException
                 | ArithmeticException ex) {

            ex.printStackTrace();
            showError(ex.getMessage());
        }
    }

    private VariableTable readVariables(List<Token> tokens) {

        VariableTable variables = new VariableTable();

        for (Token token : tokens) {

            if (token.getType() != TokenType.VARIABLE) {
                continue;
            }

            String name = token.getText();

            if (variables.contains(name)) {
                continue;
            }

            while (true) {
                String answer = JOptionPane.showInputDialog(
                    this,
                    "Enter value for " + name + ":"
                );
                if (answer == null) {
                    return null;
                }
                try {

                    double value =
                        Double.parseDouble(answer.trim());

                    if (Double.isFinite(value)) {
                        variables.set(name, value);
                        break;
                    }

                } catch (NumberFormatException ex) {
                }

                showError(
                    "Enter a finite number, for example 2.5."
                );
            }
        }

        return variables;
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

}