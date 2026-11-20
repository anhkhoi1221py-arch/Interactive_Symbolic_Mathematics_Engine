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

        Token token = new Token(TokenType.NUMBER, "12.5", 9);

        System.out.println(token.getType());
        System.out.println(token.getText());
        System.out.println(token.getPosition());
        System.out.println(token);
        scanner.close();
    }
}