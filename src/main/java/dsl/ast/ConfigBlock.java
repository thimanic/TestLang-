package dsl.ast;

import java.util.Map;

public class ConfigBlock implements Node {
    private final String baseUrl;
    private final Map<String, String> headers;

    public ConfigBlock(String baseUrl, Map<String, String> headers) {
        this.baseUrl = baseUrl;
        this.headers = headers;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    @Override
    public void accept(NodeVisitor visitor) {
        visitor.visit(this);
    }
}