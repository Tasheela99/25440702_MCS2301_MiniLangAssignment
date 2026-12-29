
package minilang.interpreter;

public enum ScopeMode {

    STATIC,
    DYNAMIC;

    public static ScopeMode fromFlag(String flag) {

        return switch (flag) {
            case "--scope=static" -> STATIC;
            case "--scope=dynamic" -> DYNAMIC;

            default -> throw new IllegalArgumentException(
                    "Unknown scope: " + flag
            );
        };
    }
}
