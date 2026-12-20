import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class TreePanel extends JPanel {

    private Node root;

    private static final int NODE_SIZE = 44;
    private static final int HORIZONTAL_GAP = 24;
    private static final int VERTICAL_GAP = 85;
    private static final int MARGIN = 25;

    private final Map<Node, Point> positions = new HashMap<>();

    private int currentX;
    private int maxY;
    private int treeWidth;

    public TreePanel() {
        setBackground(Color.WHITE);

        setFont(new Font("SansSerif", Font.BOLD, 15));

        setPreferredSize(new Dimension(400, 300));
    }

    public void setTree(Node root) {

        this.root = root;

        positions.clear();

        currentX = MARGIN;
        maxY = 0;
        treeWidth = 0;

        if (root != null) {

            calculatePositions(root, 0);

            treeWidth = currentX - HORIZONTAL_GAP + MARGIN;
        }

        int width = Math.max(400, treeWidth);

        int height = Math.max(
            300,
            maxY + NODE_SIZE / 2 + MARGIN
        );

        setPreferredSize(new Dimension(width, height));

        revalidate();
        repaint();
    }

    public void clearTree() {
        setTree(null);
    }

    private void calculatePositions(Node node, int depth) {

        if (node == null) {
            return;
        }

        calculatePositions(node.getLeft(), depth + 1);

        int width = getNodeWidth(node);

        int x = currentX + width / 2;

        int y = MARGIN + NODE_SIZE / 2
                + depth * VERTICAL_GAP;

        positions.put(node, new Point(x, y));

        currentX += width + HORIZONTAL_GAP;

        maxY = Math.max(maxY, y);

        calculatePositions(node.getRight(), depth + 1);
    }

    private int getNodeWidth(Node node) {

        FontMetrics metrics = getFontMetrics(getFont());

        String text = node.getToken().getText();

        return Math.max(
            NODE_SIZE,
            metrics.stringWidth(text) + 20
        );
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if (root == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        try {

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            g2.setFont(getFont());

            int offsetX = Math.max(
                0,
                (getWidth() - treeWidth) / 2
            );

            g2.translate(offsetX, 0);

            drawEdges(g2, root);

            drawNodes(g2, root);

        } finally {
            g2.dispose();
        }
    }

    private void drawEdges(Graphics2D g2, Node node) {

        if (node == null) {
            return;
        }

        Point parent = positions.get(node);

        g2.setColor(new Color(130, 140, 155));

        g2.setStroke(new BasicStroke(2.0f));

        if (node.getLeft() != null) {

            Point left = positions.get(node.getLeft());

            g2.drawLine(
                parent.x,
                parent.y,
                left.x,
                left.y
            );
        }

        if (node.getRight() != null) {

            Point right = positions.get(node.getRight());

            g2.drawLine(
                parent.x,
                parent.y,
                right.x,
                right.y
            );
        }

        drawEdges(g2, node.getLeft());
        drawEdges(g2, node.getRight());
    }

    private void drawNodes(Graphics2D g2, Node node) {

        if (node == null) {
            return;
        }

        Point point = positions.get(node);

        int width = getNodeWidth(node);

        int x = point.x - width / 2;
        int y = point.y - NODE_SIZE / 2;

        g2.setColor(getNodeColor(node));

        g2.fillRoundRect(
            x,
            y,
            width,
            NODE_SIZE,
            NODE_SIZE,
            NODE_SIZE
        );

        String text = node.getToken().getText();

        FontMetrics metrics = g2.getFontMetrics();

        int textX = point.x - metrics.stringWidth(text) / 2;

        int textY = point.y
                + (metrics.getAscent()
                - metrics.getDescent()) / 2;

        g2.setColor(Color.WHITE);

        g2.drawString(text, textX, textY);

        drawNodes(g2, node.getLeft());
        drawNodes(g2, node.getRight());
    }

    private Color getNodeColor(Node node) {

        TokenType type = node.getToken().getType();

        return switch (type) {

            case NUMBER -> new Color(37, 99, 235);

            case VARIABLE -> new Color(22, 140, 75);

            case NEGATE -> new Color(124, 58, 237);

            default -> new Color(194, 86, 12);
        };
    }
}