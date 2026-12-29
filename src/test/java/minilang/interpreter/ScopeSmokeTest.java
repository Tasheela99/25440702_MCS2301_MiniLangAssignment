
package minilang.interpreter;

import minilang.ast.BinaryOperator;
import static minilang.ast.BinaryOperator.ADD;
import static minilang.ast.BinaryOperator.MULTIPLY;
import minilang.ast.Expr;
import minilang.exception.EvaluationException;

public final class ScopeSmokeTest {

    public static void main(String[] args) {

        Expr program1 = new Expr.Let(
                "base",
                num(2),
                new Expr.FunctionDef(
                        "combine",
                        "n",
                        bin(ADD, var("n"), var("base")),
                        new Expr.FunctionDef(
                                "caller",
                                "base",
                                new Expr.Call(
                                        "combine",
                                        var("base")
                                ),
                                new Expr.Call(
                                        "caller",
                                        num(5)
                                )
                        )
                )
        );

        assertModes(
                program1,
                "7",
                "10"
        );

        Expr program2 = new Expr.Let(
                "multiplier",
                num(2),
                new Expr.FunctionDef(
                        "compute",
                        "n",
                        bin(
                                MULTIPLY,
                                var("n"),
                                var("multiplier")
                        ),
                        new Expr.FunctionDef(
                                "use",
                                "m",
                                new Expr.Let(
                                        "multiplier",
                                        num(5),
                                        new Expr.Call(
                                                "compute",
                                                var("m")
                                        )
                                ),
                                new Expr.Call(
                                        "use",
                                        num(4)
                                )
                        )
                )
        );

        assertModes(
                program2,
                "8",
                "20"
        );

        Expr recursive = new Expr.FunctionDef(
                "f",
                "n",
                var("n"),
                new Expr.FunctionDef(
                        "g",
                        "n",
                        new Expr.Call("f", var("n")),
                        new Expr.FunctionDef(
                                "f",
                                "n",
                                new Expr.Call("g", var("n")),
                                new Expr.Call("f", num(1))
                        )
                )
        );

        try {
            new Interpreter(ScopeMode.DYNAMIC)
                    .evaluate(recursive);

            throw new AssertionError(
                    "Expected recursive call error"
            );

        } catch (EvaluationException e) {

            if (!e.getMessage().equals(
                    "RUNTIME ERROR: Recursive function call: f"
            )) {
                throw new AssertionError(
                        e.getMessage()
                );
            }
        }

        System.out.println(
                "Scoping smoke tests passed."
        );
    }

    private static void assertModes(
            Expr expression,
            String expectedStatic,
            String expectedDynamic
    ) {

        String staticResult =
                new Interpreter(ScopeMode.STATIC)
                        .evaluate(expression)
                        .toString();

        String dynamicResult =
                new Interpreter(ScopeMode.DYNAMIC)
                        .evaluate(expression)
                        .toString();

        if (!expectedStatic.equals(staticResult)
                || !expectedDynamic.equals(dynamicResult)) {

            throw new AssertionError(
                    "Unexpected scoping results"
            );
        }

        System.out.println(
                "Static: " + staticResult
                        + ", Dynamic: " + dynamicResult
        );
    }

    private static Expr num(int value) {
        return new Expr.IntLiteral(value);
    }

    private static Expr var(String name) {
        return new Expr.Variable(name);
    }

    private static Expr bin(
            BinaryOperator operator,
            Expr left,
            Expr right
    ) {
        return new Expr.Binary(
                operator,
                left,
                right
        );
    }
}
