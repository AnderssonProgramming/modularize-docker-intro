package co.edu.escuelaing.modularizedocker.framework.http;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Simple HTTP response builder.
 */
public class HttpResponse {

    private int statusCode;
    private String reasonPhrase;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private String body;

    public static HttpResponse ok(String body) {
        HttpResponse response = new HttpResponse();
        response.statusCode = 200;
        response.reasonPhrase = "OK";
        response.body = body != null ? body : "";
        response.headers.put("Content-Type", "text/plain; charset=UTF-8");
        return response;
    }

    public static HttpResponse notFound(String path) {
        HttpResponse response = new HttpResponse();
        response.statusCode = 404;
        response.reasonPhrase = "Not Found";
        response.body = "No route for " + path;
        response.headers.put("Content-Type", "text/plain; charset=UTF-8");
        return response;
    }

    public static HttpResponse internalError(String message) {
        HttpResponse response = new HttpResponse();
        response.statusCode = 500;
        response.reasonPhrase = "Internal Server Error";
        response.body = message != null ? message : "Internal Server Error";
        response.headers.put("Content-Type", "text/plain; charset=UTF-8");
        return response;
    }

    public byte[] toBytes() {
        byte[] bodyBytes = body != null ? body.getBytes(StandardCharsets.UTF_8) : new byte[0];
        headers.put("Content-Length", String.valueOf(bodyBytes.length));

        StringBuilder sb = new StringBuilder();
        sb.append("HTTP/1.1 ")
          .append(statusCode)
          .append(' ')
          .append(reasonPhrase)
          .append("\r\n");
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\r\n");
        }
        sb.append("\r\n");

        byte[] headerBytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[headerBytes.length + bodyBytes.length];
        System.arraycopy(headerBytes, 0, result, 0, headerBytes.length);
        System.arraycopy(bodyBytes, 0, result, headerBytes.length, bodyBytes.length);
        return result;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }
}
