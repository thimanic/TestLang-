package dsl.ast;

import java.util.Map;
import java.util.HashMap;

public class HttpRequest implements Node {
    public enum Method {
        GET, POST, PUT, DELETE
    }

    private final Method method;
    private final String path;
    private final String body;
    private final Map<String, String> headers;

    public HttpRequest(Method method, String path, String body) {
        this(method, path, body, new HashMap<>());
    }

    public HttpRequest(Method method, String path, String body, Map<String, String> headers) {
        this.method = method;
        this.path = path;
        this.body = body;
        this.headers = headers != null ? headers : new HashMap<>();
    }

    public Method getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getBody() {
        return body;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    @Override
    public void accept(NodeVisitor visitor) {
        visitor.visit(this);
    }
}