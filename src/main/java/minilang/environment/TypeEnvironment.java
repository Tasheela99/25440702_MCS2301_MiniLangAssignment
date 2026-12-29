
package minilang.environment;

import java.util.Map;
import java.util.Optional;

import minilang.typechecker.Type;

public final class TypeEnvironment {

    private final TypeEnvironment parent;
    private final Map<String, Type> bindings;

    private TypeEnvironment(
            TypeEnvironment parent,
            Map<String, Type> bindings
    ) {
        this.parent = parent;
        this.bindings = Map.copyOf(bindings);
    }

    public static TypeEnvironment empty() {
        return new TypeEnvironment(
                null,
                Map.of()
        );
    }

    public TypeEnvironment bind(
            String name,
            Type type
    ) {
        return new TypeEnvironment(
                this,
                Map.of(name, type)
        );
    }

    public Optional<Type> lookup(String name) {
        Type type = bindings.get(name);

        if (type != null) {
            return Optional.of(type);
        }

        return parent == null
                ? Optional.empty()
                : parent.lookup(name);
    }
}
