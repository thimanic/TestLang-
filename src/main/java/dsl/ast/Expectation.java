package dsl.ast;

public class Expectation implements Node {
    public enum Type {
        STATUS,
        HEADER,
        BODY
    }

    private final Type type;
    private final String field;
    private final String operator;
    private final String value;

    public Expectation(Type type, String field, String operator, String value) {
        this.type = type;
        this.field = field;
        this.operator = operator;
        this.value = value;
    }

    public Type getType() {
        return type;
    }

    public String getField() {
        return field;
    }

    public String getOperator() {
        return operator;
    }

    public String getValue() {
        return value;
    }

    @Override
    public void accept(NodeVisitor visitor) {
        visitor.visit(this);
    }
}