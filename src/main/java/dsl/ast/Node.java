package dsl.ast;

/**
 * Base interface for all AST nodes in TestLang++.
 */
public interface Node {
    void accept(NodeVisitor visitor);
}