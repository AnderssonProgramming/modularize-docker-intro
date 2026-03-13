package co.edu.escuelaing.modularizedocker;

import co.edu.escuelaing.modularizedocker.framework.http.HttpRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HttpRequestTest {

    @Test
    void parsesPathAndQueryParametersFromRawRequest() {
        HttpRequest request = HttpRequest.fromRaw("GET /greeting?name=Alice&city=Bogota HTTP/1.1\r\nHost: localhost\r\n\r\n");

        assertEquals("GET", request.getMethod());
        assertEquals("/greeting", request.getPath());
        assertEquals("Alice", request.getQueryParam("name"));
        assertEquals("Bogota", request.getQueryParam("city"));
    }

    @Test
    void decodesQueryParameterValues() {
        HttpRequest request = HttpRequest.fromRaw("GET /greeting?name=Andersson%20Sanchez HTTP/1.1\r\nHost: localhost\r\n\r\n");

        assertEquals("Andersson Sanchez", request.getQueryParam("name"));
    }
}
