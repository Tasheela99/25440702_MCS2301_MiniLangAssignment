
package minilang.ast;

import java.util.Objects;

public final class AstPrinter {

    private AstPrinter() {
    }

    public static String print(Expr expr) {
        Objects.requireNonNull(expr, "expr");

        if (expr instanceof Expr.IntLiteral literal) {
            return Integer.toString(literal.value());
        }

        if (expr instanceof Expr.BoolLiteral literal) {
            return Boolean.toString(literal.value());
        }

        if (expr instanceof Expr.Variable variable) {
            return variable.name();
        }

        if (expr instanceof Expr.Binary binary) {
            return list(
                    binary.operator().symbol(),
                    print(binary.left()),
                    print(binary.right())
            );
        }

        if (expr instanceof Expr.Not not) {
            return list(
                    "not",
                    print(not.operand())
            );
        }

        if (expr instanceof Expr.Let let) {
            return list(
                    "let",
                    let.name(),
                    print(let.value()),
                    print(let.body())
            );
        }

        if (expr instanceof Expr.If conditional) {
            return list(
                    "if",
                    print(conditional.condition()),
                    print(conditional.thenBranch()),
                    print(conditional.elseBranch())
            );
        }

        if (expr instanceof Expr.FunctionDef function) {
            return list(
                    "fun",
                    function.name(),
                    function.parameter(),
                    print(function.functionBody()),
                    print(function.body())
            );
        }

        if (expr instanceof Expr.Call call) {
            return list(
                    "call",
                    call.name(),
                    print(call.argument())
            );
        }

        if (expr instanceof Expr.Max max) {
            return list(
                    "max",
                    print(max.left()),
                    print(max.right())
            );
        }

        throw new IllegalArgumentException(
                "Unsupported expression: " + expr
        );
    }

    private static String list(String... parts) {
        return "(" + String.join(" ", parts) + ")";
    }
}
