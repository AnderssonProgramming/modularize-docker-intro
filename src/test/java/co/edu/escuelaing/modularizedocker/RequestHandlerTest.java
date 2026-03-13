package co.edu.escuelaing.modularizedocker;

import co.edu.escuelaing.modularizedocker.app.controllers.HelloController;
import co.edu.escuelaing.modularizedocker.framework.http.HttpRequest;
import co.edu.escuelaing.modularizedocker.framework.http.HttpResponse;
import co.edu.escuelaing.modularizedocker.framework.routing.RequestHandler;
import co.edu.escuelaing.modularizedocker.framework.routing.RouteRegistry;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Simple test that verifies the reflection-based dispatching and @RequestParam handling.
 */
class RequestHandlerTest {

    @Test
    void greetingEndpointReturnsPersonalizedMessage() throws Exception {
        HelloController controller = new HelloController();
        RouteRegistry registry = new RouteRegistry();

        Method greetingMethod = HelloController.class.getMethod("greeting", String.class);
        registry.register("/greeting", controller, greetingMethod);

        RequestHandler handler = new RequestHandler(registry);
        HttpRequest request = HttpRequest.fromRaw("GET /greeting?name=Alice HTTP/1.1\r\nHost: localhost\r\n\r\n");
        HttpResponse response = handler.handle(request);

        assertEquals(200, response.getStatusCode());
        String body = response.getBody();
        // Body is a tiny JSON string, just check that it contains the name
        assertTrue(body.contains("Alice"));
    }

    @Test
    void greetingEndpointUsesDefaultValueWhenNameIsMissing() throws Exception {
        HelloController controller = new HelloController();
        RouteRegistry registry = new RouteRegistry();

        Method greetingMethod = HelloController.class.getMethod("greeting", String.class);
        registry.register("/greeting", controller, greetingMethod);

        RequestHandler handler = new RequestHandler(registry);
        HttpRequest request = HttpRequest.fromRaw("GET /greeting HTTP/1.1\r\nHost: localhost\r\n\r\n");
        HttpResponse response = handler.handle(request);

        assertEquals(200, response.getStatusCode());
        assertTrue(response.getBody().contains("World"));
    }

    @Test
    void returnsNotFoundWhenRouteDoesNotExist() {
        RouteRegistry registry = new RouteRegistry();
        RequestHandler handler = new RequestHandler(registry);

        HttpRequest request = HttpRequest.fromRaw("GET /missing HTTP/1.1\r\nHost: localhost\r\n\r\n");
        HttpResponse response = handler.handle(request);

        assertEquals(404, response.getStatusCode());
        assertTrue(response.getBody().contains("No route for /missing"));
    }
}
