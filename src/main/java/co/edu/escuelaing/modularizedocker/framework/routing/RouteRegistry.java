package co.edu.escuelaing.modularizedocker.framework.routing;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores the mapping between HTTP paths and controller methods.
 */
public class RouteRegistry {

    public static class Handler {
        private final Object controller;
        private final Method method;

        public Handler(Object controller, Method method) {
            this.controller = controller;
            this.method = method;
        }

        public Object getController() {
            return controller;
        }

        public Method getMethod() {
            return method;
        }
    }

    private final Map<String, Handler> routes = new HashMap<>();

    public void register(String path, Object controller, Method method) {
        routes.put(path, new Handler(controller, method));
    }

    public Handler get(String path) {
        return routes.get(path);
    }
}
