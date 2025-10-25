package dsl.ast;

import java.util.List;

public class TestBlock implements Node {
    private final String name;
    private final HttpRequest request;
    private final List<Expectation> expectations;

    public TestBlock(String name, HttpRequest request, List<Expectation> expectations) {
        this.name = name;
        this.request = request;
        this.expectations = expectations;
    }

    public String getName() {
        return name;
    }

    public HttpRequest getRequest() {
        return request;
    }

    public List<Expectation> getExpectations() {
        return expectations;
    }

    @Override
    public void accept(NodeVisitor visitor) {
        visitor.visit(this);
    }
}