
package minilang.environment;

import java.util.Map;
import java.util.Optional;

import minilang.interpreter.Value;

public final class RuntimeEnvironment {

    private final RuntimeEnvironment parent;
    private final Map<String, Value> bindings;

    private RuntimeEnvironment(
            RuntimeEnvironment parent,
            Map<String, Value> bindings
    ) {
        this.parent = parent;
        this.bindings = Map.copyOf(bindings);
    }

    public static RuntimeEnvironment empty() {
        return new RuntimeEnvironment(
                null,
                Map.of()
        );
    }

    public RuntimeEnvironment bind(
            String name,
            Value value
    ) {
        return new RuntimeEnvironment(
                this,
                Map.of(name, value)
        );
    }

    public Optional<Value> lookup(String name) {

        Value value = bindings.get(name);

        if (value != null) {
            return Optional.of(value);
        }

        return parent == null
                ? Optional.empty()
                : parent.lookup(name);
    }
}
