
package minilang.typechecker;

public enum Type {

    INT("int"),
    BOOL("bool"),
    FUNCTION("int -> int");

    private final String label;

    Type(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
