
package minilang.lexer;

import java.util.List;

import minilang.exception.ParseException;

public final class LexerSmokeTest {

    public static void main(String[] args) {

        assertTypes(
                "max(1 + 2, 3) * 2",
                TokenType.MAX,
                TokenType.LEFT_PAREN,
                TokenType.INTEGER,
                TokenType.PLUS,
                TokenType.INTEGER,
                TokenType.COMMA,
                TokenType.INTEGER,
                TokenType.RIGHT_PAREN,
                TokenType.STAR,
                TokenType.INTEGER,
                TokenType.EOF
        );

        assertTypes(
                "true or false xor true and false",
                TokenType.TRUE,
                TokenType.OR,
                TokenType.FALSE,
                TokenType.XOR,
                TokenType.TRUE,
                TokenType.AND,
                TokenType.FALSE,
                TokenType.EOF
        );

        assertTypes(
                "2 ^ 3 ^ 2 - 4 - 1 * 2",
                TokenType.INTEGER,
                TokenType.CARET,
                TokenType.INTEGER,
                TokenType.CARET,
                TokenType.INTEGER,
                TokenType.MINUS,
                TokenType.INTEGER,
                TokenType.MINUS,
                TokenType.INTEGER,
                TokenType.STAR,
                TokenType.INTEGER,
                TokenType.EOF
        );

        assertTypes(
                "let max_value = 8 in max_value == 8 # expect",
                TokenType.LET,
                TokenType.IDENTIFIER,
                TokenType.EQUAL,
                TokenType.INTEGER,
                TokenType.IN,
                TokenType.IDENTIFIER,
                TokenType.EQUAL_EQUAL,
                TokenType.INTEGER,
                TokenType.EOF
        );

        List<Token> tokens = new Lexer("let\r\n  x").tokenize();

        if (!tokens.get(1).equals(
                new Token(TokenType.IDENTIFIER, "x", 2, 3))) {

            throw new AssertionError("Incorrect source position");
        }

        try {
            new Lexer("1 +\n@").tokenize();

            throw new AssertionError("Expected ParseException");

        } catch (ParseException e) {
            if (!e.getMessage().equals(
                    "PARSE ERROR at 2:1: expected valid token")) {

                throw new AssertionError(e.getMessage());
            }
        }

        System.out.println("Lexer smoke tests passed.");
    }

    private static void assertTypes(
            String source,
            TokenType... expected
    ) {
        List<TokenType> actual = new Lexer(source)
                .tokenize()
                .stream()
                .map(Token::type)
                .toList();

        if (!actual.equals(List.of(expected))) {
            throw new AssertionError(
                    "Unexpected tokens: " + actual
            );
        }
    }
}
