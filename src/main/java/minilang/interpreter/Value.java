
package minilang.interpreter;

import minilang.ast.Expr;
import minilang.environment.RuntimeEnvironment;

public sealed interface Value permits
        Value.IntValue,
        Value.BoolValue,
        Value.FunctionValue {

    record IntValue(
            int value
    ) implements Value {

        @Override
        public String toString() {
            return Integer.toString(value);
        }
    }

    record BoolValue(
            boolean value
    ) implements Value {

        @Override
        public String toString() {
            return Boolean.toString(value);
        }
    }

    record FunctionValue(
            String parameter,
            Expr body,
            RuntimeEnvironment closure
    ) implements Value {
    }
}
