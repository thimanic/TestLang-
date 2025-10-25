package dsl.ast;

import java.util.List;

public class Program implements Node {
    private final ConfigBlock config;
    private final List<VariableDecl> variables;
    private final List<TestBlock> tests;

    public Program(ConfigBlock config, List<VariableDecl> variables, List<TestBlock> tests) {
        this.config = config;
        this.variables = variables;
        this.tests = tests;
    }

    public ConfigBlock getConfig() {
        return config;
    }

    public List<VariableDecl> getVariables() {
        return variables;
    }

    public List<TestBlock> getTests() {
        return tests;
    }

    @Override
    public void accept(NodeVisitor visitor) {
        visitor.visit(this);
    }
}