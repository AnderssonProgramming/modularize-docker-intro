package co.edu.escuelaing.modularizedocker.framework.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Very small HTTP request representation supporting GET + query parameters.
 */
public class HttpRequest {

    private final String method;
    private final String path;
    private final Map<String, String> queryParams;

    public HttpRequest(String method, String path, Map<String, String> queryParams) {
        this.method = method;
        this.path = path;
        this.queryParams = queryParams;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getQueryParam(String name) {
        return queryParams.get(name);
    }

    public Map<String, String> getQueryParams() {
        return queryParams;
    }

    public static HttpRequest parse(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        String requestLine = reader.readLine();
        if (requestLine == null || requestLine.isEmpty()) {
            throw new IOException("Empty request");
        }
        String[] parts = requestLine.split(" ");
        String method = parts[0];
        String fullPath = parts[1];

        String path = fullPath;
        String query = null;
        int qIdx = fullPath.indexOf('?');
        if (qIdx >= 0) {
            path = fullPath.substring(0, qIdx);
            query = fullPath.substring(qIdx + 1);
        }

        Map<String, String> queryParams = parseQuery(query);

        // consume and ignore headers for this tiny framework
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            // no-op
        }

        return new HttpRequest(method, path, queryParams);
    }

    public static HttpRequest fromRaw(String raw) {
        String[] lines = raw.split("\r?\n");
        String requestLine = lines[0];
        String[] parts = requestLine.split(" ");
        String method = parts[0];
        String fullPath = parts[1];
        String path = fullPath;
        String query = null;
        int qIdx = fullPath.indexOf('?');
        if (qIdx >= 0) {
            path = fullPath.substring(0, qIdx);
            query = fullPath.substring(qIdx + 1);
        }
        return new HttpRequest(method, path, parseQuery(query));
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return params;
        }
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            String key = decode(kv[0]);
            String value = kv.length > 1 ? decode(kv[1]) : "";
            params.put(key, value);
        }
        return params;
    }

    private static String decode(String s) {
        return java.net.URLDecoder.decode(s, StandardCharsets.UTF_8);
    }
}
