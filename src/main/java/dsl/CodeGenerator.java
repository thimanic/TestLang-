package dsl;

import dsl.ast.*;
import java.util.*;
import java.util.stream.Collectors;

public class CodeGenerator implements NodeVisitor {
    private final StringBuilder code = new StringBuilder();
    private final Map<String, String> variables = new HashMap<>();
    private ConfigBlock configBlock;

    public String generate(Program program) {
        program.accept(this);
        return code.toString();
    }

    @Override
    public void visit(Program program) {
        // Store config for later use
        this.configBlock = program.getConfig();
        
        // Generate class header
        code.append("import org.junit.jupiter.api.*;\n");
        code.append("import java.net.http.*;\n");
        code.append("import java.net.URI;\n");
        code.append("import static org.junit.jupiter.api.Assertions.*;\n");
        code.append("import java.util.*;\n\n");
        code.append("public class GeneratedTests {\n\n");

        // Generate fields
        code.append("    private static HttpClient httpClient;\n");
        code.append("    private static String baseUrl;\n");
        code.append("    private static Map<String, String> defaultHeaders = new HashMap<>();\n\n");

        // Generate setup method
        generateSetup();

        // Process variables
        program.getVariables().forEach(v -> v.accept(this));

        // Process test blocks
        program.getTests().forEach(t -> t.accept(this));

        // Close class
        code.append("}\n");
    }

    private void generateSetup() {
        code.append("    @BeforeAll\n");
        code.append("    static void setup() {\n");
        code.append("        httpClient = HttpClient.newBuilder()\n");
        code.append("            .version(HttpClient.Version.HTTP_2)\n");
        code.append("            .followRedirects(HttpClient.Redirect.NORMAL)\n");
        code.append("            .build();\n\n");
        
        if (configBlock != null) {
            code.append("        baseUrl = \"").append(configBlock.getBaseUrl()).append("\";\n\n");
            
            if (!configBlock.getHeaders().isEmpty()) {
                configBlock.getHeaders().forEach((key, value) ->
                    code.append("        defaultHeaders.put(\"").append(key).append("\", \"")
                        .append(value).append("\");\n")
                );
            }
        } else {
            code.append("        baseUrl = \"http://localhost:8080\";\n");
        }
        
        code.append("    }\n\n");
    }

    @Override
    public void visit(ConfigBlock configBlock) {
        // Already handled in visit(Program)
    }

    @Override
    public void visit(VariableDecl variableDecl) {
        variables.put(variableDecl.getName(), variableDecl.getValue());
    }

    @Override
    public void visit(TestBlock testBlock) {
        code.append("    @Test\n");
        code.append("    void test").append(testBlock.getName()).append("() throws Exception {\n");
        
        // Generate request
        testBlock.getRequest().accept(this);
        
        // Generate expectations
        testBlock.getExpectations().forEach(e -> e.accept(this));
        
        code.append("    }\n\n");
    }

    @Override
    public void visit(HttpRequest request) {
        code.append("        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()\n");
        code.append("            .uri(URI.create(baseUrl + \"").append(replaceVariables(request.getPath())).append("\"));\n\n");
        
        code.append("        defaultHeaders.forEach(requestBuilder::header);\n\n");
        
        if (request.getBody() != null) {
            code.append("        String requestBody = \"").append(escapeJava(replaceVariables(request.getBody()))).append("\";\n");
            code.append("        requestBuilder.method(\"").append(request.getMethod()).append("\", HttpRequest.BodyPublishers.ofString(requestBody));\n");
        } else {
            code.append("        requestBuilder.method(\"").append(request.getMethod()).append("\", HttpRequest.BodyPublishers.noBody());\n");
        }
        
        code.append("\n        HttpResponse<String> response = httpClient.send(requestBuilder.build(),\n");
        code.append("            HttpResponse.BodyHandlers.ofString());\n\n");
    }

    @Override
    public void visit(Expectation expectation) {
        switch (expectation.getType()) {
            case STATUS:
                code.append("        assertEquals(").append(expectation.getValue())
                    .append(", response.statusCode());\n");
                break;
                
            case HEADER:
                if ("contains".equals(expectation.getOperator())) {
                    code.append("        assertTrue(response.headers().firstValue(\"")
                        .append(expectation.getField()).append("\")\n")
                        .append("            .orElse(\"\").contains(\"")
                        .append(escapeJava(expectation.getValue())).append("\"));\n");
                }
                break;
                
            case BODY:
                if ("contains".equals(expectation.getOperator())) {
                    code.append("        assertTrue(response.body().contains(\"")
                        .append(escapeJava(expectation.getValue())).append("\"));\n");
                }
                break;
        }
    }

    private String replaceVariables(String text) {
        String result = text;
        for (Map.Entry<String, String> var : variables.entrySet()) {
            result = result.replace("$" + var.getKey(), var.getValue());
        }
        return result;
    }

    private String escapeJava(String text) {
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}