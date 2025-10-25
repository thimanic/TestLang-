package dsl.ast;

/**
 * Visitor interface for AST nodes.
 */
public interface NodeVisitor {
    void visit(Program program);
    void visit(ConfigBlock configBlock);
    void visit(VariableDecl variableDecl);
    void visit(TestBlock testBlock);
    void visit(HttpRequest httpRequest);
    void visit(Expectation expectation);
}