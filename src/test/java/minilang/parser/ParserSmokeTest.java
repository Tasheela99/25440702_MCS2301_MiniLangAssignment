
package minilang.parser;

import minilang.ast.AstPrinter;
import minilang.exception.ParseException;
import minilang.lexer.Lexer;

public final class ParserSmokeTest {

    public static void main(String[] args) {

        assertAst(
                "2 ^ 3 ^ 2 - 4 - 1 * 2",
                "(- (- (^ 2 (^ 3 2)) 4) (* 1 2))"
        );

        assertAst(
                "max(1 + 2, 3) * 2",
                "(* (max (+ 1 2) 3) 2)"
        );

        assertAst(
                "true or false xor true and false",
                "(or true (xor false (and true false)))"
        );

        assertAst(
                "let x = 10 in if x < 20 then x + 1 else 0",
                "(let x 10 (if (< x 20) (+ x 1) 0))"
        );

        assertAst(
                "let fun f(n) = n * 2 in f(5)",
                "(fun f n (* n 2) (call f 5))"
        );

        assertAst(
                "not 1 < 2",
                "(not (< 1 2))"
        );

        assertAst(
                "(2 + 3) * 4",
                "(* (+ 2 3) 4)"
        );

        assertError(
                "max(1, 2",
                "PARSE ERROR at 1:9: expected )"
        );

        assertError(
                "1 < 2 < 3",
                "PARSE ERROR at 1:7: expected EOF"
        );

        System.out.println("Parser smoke tests passed.");
    }

    private static void assertAst(
            String source,
            String expected
    ) {
        Lexer lexer = new Lexer(source);

        Parser parser = new Parser(
                lexer.tokenize()
        );

        String actual = AstPrinter.print(
                parser.parse()
        );

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    "Expected: " + expected
                            + "\nActual: " + actual
            );
        }

        System.out.println(actual);
    }

    private static void assertError(
            String source,
            String expected
    ) {
        try {
            new Parser(
                    new Lexer(source).tokenize()
            ).parse();

            throw new AssertionError(
                    "Expected parse error"
            );

        } catch (ParseException e) {
            if (!expected.equals(e.getMessage())) {
                throw new AssertionError(
                        e.getMessage()
                );
            }

            System.out.println(e.getMessage());
        }
    }
}
