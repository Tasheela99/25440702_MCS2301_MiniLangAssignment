
package minilang.typechecker;

import minilang.ast.Expr;
import minilang.exception.TypeException;
import minilang.lexer.Lexer;
import minilang.parser.Parser;

public final class TypeCheckerSmokeTest {

    public static void main(String[] args) {

        assertType(
                "2 ^ 3 ^ 2 - 4 - 1 * 2",
                Type.INT
        );

        assertType(
                "max(1 + 2, 3) * 2",
                Type.INT
        );

        assertType(
                "true or false xor true and false",
                Type.BOOL
        );

        assertType(
                "let x = 10 in if x < 20 then x + 1 else 0",
                Type.INT
        );

        assertType(
                "let fun f(n) = n * 2 in f(5)",
                Type.INT
        );

        assertType(
                "let x = true in let x = 10 in x + 1",
                Type.INT
        );

        assertError(
                "10 + true",
                "TYPE ERROR: Operator +: expected int but found bool"
        );

        assertError(
                "if true then 1 else false",
                "TYPE ERROR: If branches must have the same type"
        );

        assertError(
                "x + 1",
                "TYPE ERROR: Undeclared variable: x"
        );

        assertError(
                "let fun f(n) = n + 1 in f(true)",
                "TYPE ERROR: Argument of f: expected int but found bool"
        );

        assertError(
                "true == false",
                "TYPE ERROR: Operator ==: expected int but found bool"
        );

        assertError(
                "let fun f(n) = true in f(1)",
                "TYPE ERROR: Function f return: expected int but found bool"
        );

        assertError(
                "let fun f(n) = f(n) in f(1)",
                "TYPE ERROR: Undeclared function: f"
        );

        System.out.println(
                "Type checker smoke tests passed."
        );
    }

    private static Expr parse(String source) {
        return new Parser(
                new Lexer(source).tokenize()
        ).parse();
    }

    private static void assertType(
            String source,
            Type expected
    ) {
        Type actual = new TypeChecker()
                .check(parse(source));

        if (actual != expected) {
            throw new AssertionError(
                    "Expected " + expected
                            + " but found " + actual
            );
        }

        System.out.println("OK: " + actual);
    }

    private static void assertError(
            String source,
            String expected
    ) {
        try {
            new TypeChecker().check(parse(source));

            throw new AssertionError(
                    "Expected type error"
            );

        } catch (TypeException e) {
            if (!expected.equals(e.getMessage())) {
                throw new AssertionError(
                        e.getMessage()
                );
            }

            System.out.println(e.getMessage());
        }
    }
}
