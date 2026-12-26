import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Parser{
    private int priority(TokenType type){
        return switch (type) {
            case PLUS, MINUS -> 1;
            case MULTIPLY, DIVIDE -> 2;
            case NEGATE -> 3;
            case POWER -> 4;
            default -> 0;
        };
    }

    public List<Token> toPostfix(List<Token> tokens){
        List<Token> output = new ArrayList<>();
        Stack<Token> operator = new Stack<>();
        boolean expectOperand = true;

        for (Token token : tokens){
            TokenType type = token.getType();

            if (type == TokenType.NUMBER || type == TokenType.VARIABLE){
                if (!expectOperand){
                    throw new IllegalArgumentException(
                        "Unexpected operand '" + token.getText() + "' at " + token.getPosition()
                    );
                }
                output.add(token);
                expectOperand = false;
            }else if (type == TokenType.LEFT_PAREN){
                if (!expectOperand){
                    throw new IllegalArgumentException(
                        "Unexpected '(' at " + token.getPosition()
                    );
                }
                operator.push(token);
                expectOperand = true;
            }else if (type == TokenType.RIGHT_PAREN){
                if (expectOperand){
                    throw new IllegalArgumentException(
                        "Unexpected ')' at " + token.getPosition()
                    );
                }
                while (!operator.isEmpty() && operator.peek().getType()
                    != TokenType.LEFT_PAREN){
                    output.add(operator.pop());
                }
                if (operator.isEmpty()){
                    throw new IllegalArgumentException("Unexpected ')' at " + token.getPosition());
                }
                operator.pop();
                expectOperand = false;
            }else {
                if (expectOperand){
                    if (type == TokenType.MINUS){
                        Token negative = new Token(
                            TokenType.NEGATE,
                            "NEGATE",
                            token.getPosition()
                        );
                        operator.push(negative);
                        continue;
                    }
                    throw new IllegalArgumentException(
                        "Expected an operand before  '" + token.getText()
                        + "' at " + token.getPosition()
                    );
                }

                while (!operator.isEmpty()
                    && operator.peek().getType() != TokenType.LEFT_PAREN
                    && (priority(operator.peek().getType()) > priority(type)
                       || (priority(operator.peek().getType()) == priority(type) 
                       && type != TokenType.POWER))){
                    output.add(operator.pop());
                }
                operator.push(token);
                expectOperand = true;
            }
        }

        if (expectOperand){
            throw new IllegalArgumentException(
                "Expected an operand at the end of expression"
            );
        }

        while (!operator.isEmpty()){
            Token token = operator.pop();
            if (token.getType() == TokenType.LEFT_PAREN){
                throw new IllegalArgumentException("Unclosed '(' at " + token.getPosition());
            }
            output.add(token);
        }
        return output;
    }
}