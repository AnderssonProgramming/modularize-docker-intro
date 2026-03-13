package co.edu.escuelaing.modularizedocker;

import co.edu.escuelaing.modularizedocker.app.controllers.HelloController;
import co.edu.escuelaing.modularizedocker.framework.routing.RouteRegistry;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class RouteRegistryTest {

    @Test
    void registerAndRetrieveRouteHandler() throws Exception {
        HelloController controller = new HelloController();
        Method method = HelloController.class.getMethod("hello");

        RouteRegistry registry = new RouteRegistry();
        registry.register("/hello", controller, method);

        RouteRegistry.Handler handler = registry.get("/hello");
        assertNotNull(handler);
        assertEquals(controller, handler.getController());
        assertEquals(method, handler.getMethod());
    }
}
