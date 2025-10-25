package dsl;

import dsl.ast.ConfigBlock;
import java.util.List;
import dsl.ast.VariableDecl;

public class ParserHelpers {
    public static class Pair {
        public final ConfigBlock config;
        public final List<VariableDecl> vars;
        
        public Pair(ConfigBlock config, List<VariableDecl> vars) {
            this.config = config;
            this.vars = vars;
        }
    }
}