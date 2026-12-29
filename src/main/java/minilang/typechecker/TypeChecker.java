
package minilang.typechecker;

import minilang.ast.Expr;
import minilang.environment.TypeEnvironment;
import minilang.exception.TypeException;
import static minilang.typechecker.Type.BOOL;
import static minilang.typechecker.Type.FUNCTION;
import static minilang.typechecker.Type.INT;

public final class TypeChecker {

    public Type check(Expr expression) {
        return infer(
                expression,
                TypeEnvironment.empty()
        );
    }

    private Type infer(
            Expr expr,
            TypeEnvironment env
    ) {

        if (expr instanceof Expr.IntLiteral) {
            return INT;
        }

        if (expr instanceof Expr.BoolLiteral) {
            return BOOL;
        }

        if (expr instanceof Expr.Variable variable) {

            Type type = env.lookup(variable.name())
                    .orElseThrow(() -> new TypeException(
                            "Undeclared variable: "
                                    + variable.name()
                    ));

            if (type == FUNCTION) {
                throw new TypeException(
                        "Function cannot be used as a value: "
                                + variable.name()
                );
            }

            return type;
        }

        if (expr instanceof Expr.Binary binary) {
            return checkBinary(binary, env);
        }

        if (expr instanceof Expr.Not not) {

            require(
                    infer(not.operand(), env),
                    BOOL,
                    "Operator not"
            );

            return BOOL;
        }

        if (expr instanceof Expr.Let let) {

            Type valueType = infer(
                    let.value(),
                    env
            );

            return infer(
                    let.body(),
                    env.bind(let.name(), valueType)
            );
        }

        if (expr instanceof Expr.If conditional) {

            require(
                    infer(conditional.condition(), env),
                    BOOL,
                    "If condition"
            );

            Type thenType = infer(
                    conditional.thenBranch(),
                    env
            );

            Type elseType = infer(
                    conditional.elseBranch(),
                    env
            );

            if (thenType != elseType) {
                throw new TypeException(
                        "If branches must have the same type"
                );
            }

            return thenType;
        }

        if (expr instanceof Expr.FunctionDef function) {

            TypeEnvironment functionEnv = env.bind(
                    function.parameter(),
                    INT
            );

            require(
                    infer(function.functionBody(), functionEnv),
                    INT,
                    "Function " + function.name() + " return"
            );

            return infer(
                    function.body(),
                    env.bind(function.name(), FUNCTION)
            );
        }

        if (expr instanceof Expr.Call call) {

            Type calleeType = env.lookup(call.name())
                    .orElseThrow(() -> new TypeException(
                            "Undeclared function: "
                                    + call.name()
                    ));

            require(
                    calleeType,
                    FUNCTION,
                    "Function call " + call.name()
            );

            require(
                    infer(call.argument(), env),
                    INT,
                    "Argument of " + call.name()
            );

            return INT;
        }

        if (expr instanceof Expr.Max max) {

            require(
                    infer(max.left(), env),
                    INT,
                    "First argument of max"
            );

            require(
                    infer(max.right(), env),
                    INT,
                    "Second argument of max"
            );

            return INT;
        }

        throw new IllegalArgumentException(
                "Unsupported expression: " + expr
        );
    }

    private Type checkBinary(
            Expr.Binary binary,
            TypeEnvironment env
    ) {

        Type left = infer(binary.left(), env);
        Type right = infer(binary.right(), env);

        String context =
                "Operator " + binary.operator().symbol();

        return switch (binary.operator()) {

            case ADD, SUBTRACT, MULTIPLY,
                 DIVIDE, POWER -> {

                require(left, INT, context);
                require(right, INT, context);

                yield INT;
            }

            case LESS_THAN, EQUALS -> {

                require(left, INT, context);
                require(right, INT, context);

                yield BOOL;
            }

            case AND, OR, XOR -> {

                require(left, BOOL, context);
                require(right, BOOL, context);

                yield BOOL;
            }
        };
    }

    private void require(
            Type actual,
            Type expected,
            String context
    ) {
        if (actual != expected) {
            throw new TypeException(
                    context
                            + ": expected " + expected
                            + " but found " + actual
            );
        }
    }
}
