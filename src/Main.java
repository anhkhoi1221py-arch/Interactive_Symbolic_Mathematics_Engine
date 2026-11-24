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

        for (Token token : tokens) {
            System.out.println(token);
        }

        scanner.close();
    }
}