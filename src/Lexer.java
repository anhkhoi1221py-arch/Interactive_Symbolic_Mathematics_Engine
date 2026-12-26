import java.util.ArrayList;
import java.util.List;

public class Lexer {
    private final String input;
    private int position;

    public Lexer( String input){
        this.input = input;
        this.position = 0;
    }
    
    private Token readNumber() {
        int start = position;
        while (position < input.length()
            && input.charAt(position) >= '0'
            && input.charAt(position) <= '9') {
         position++;
        }

        if (position < input.length()
                && input.charAt(position) == '.') {
            position++;

            int decimalStart = position;

            while (position < input.length()
                && input.charAt(position) >= '0'
                && input.charAt(position) <= '9') {
              position++;
            }
            if (position == decimalStart) {
                throw new IllegalArgumentException(
                "There needs to be a digit after '.' at " + position
                );
            }
        }

        if (position < input.length()
               && input.charAt(position) == '.') {
            throw new IllegalArgumentException(
            "Unexpected '.' at " + position
            );
        }
        return new Token(TokenType.NUMBER, input.substring(start, position), start);
    }

    private boolean isLetter(char character) {
        return (character >= 'a' && character <= 'z')
           || (character >= 'A' && character <= 'Z');
    }
    
    private Token readVariable() {
        int start = position;
        position++;
        while (position < input.length()){
            char current = input.charAt(position);
            boolean isDigit = current >= '0' && current <= '9';
            if (!isLetter(current) && !isDigit) {
                break;
            }
            position++;
        }
        return new Token(TokenType.VARIABLE, input.substring(start, position), start);
    }

    public List<Token> tokenize() {
        position = 0;
        List<Token> tokens = new ArrayList<>();

        while (position < input.length()){
            char current = input.charAt(position);

            if (Character.isWhitespace(current)) {
                position++;
                continue;
            }
            if ( current >= '0' && current <= '9'){
                Token token = readNumber();
                tokens.add(token);
                continue;
            }
            if (isLetter(current)) {
                Token token = readVariable();
                tokens.add(token);
                continue;
            }
            TokenType type;

            switch (current) {
                case '+' -> type = TokenType.PLUS;
                case '-' -> type = TokenType.MINUS;
                case '*' -> type = TokenType.MULTIPLY;
                case '/' -> type = TokenType.DIVIDE;
                case '^' -> type = TokenType.POWER;
                case '(' -> type = TokenType.LEFT_PAREN;
                case ')' -> type = TokenType.RIGHT_PAREN;
                default -> type = null;
            }
            if (type != null) {
                Token token = new Token(type, String.valueOf(current), position);
                tokens.add(token);
            }else {
                throw new IllegalArgumentException(
                    "Unexpected character '" + current + "' at "+ position
                );
            }
            position++;
        }
        return tokens;
    }
}
