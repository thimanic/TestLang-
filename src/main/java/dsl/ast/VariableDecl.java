package dsl.ast;

public class VariableDecl implements Node {
    private final String name;
    private final String value;

    public VariableDecl(String name, String value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    @Override
    public void accept(NodeVisitor visitor) {
        visitor.visit(this);
    }
}