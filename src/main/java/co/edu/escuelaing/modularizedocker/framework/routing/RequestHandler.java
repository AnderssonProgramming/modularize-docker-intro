package co.edu.escuelaing.modularizedocker.framework.routing;

import co.edu.escuelaing.modularizedocker.framework.annotations.RequestParam;
import co.edu.escuelaing.modularizedocker.framework.http.HttpRequest;
import co.edu.escuelaing.modularizedocker.framework.http.HttpResponse;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * Uses reflection to invoke controller methods for incoming requests.
 */
public class RequestHandler {

    private final RouteRegistry routeRegistry;

    public RequestHandler(RouteRegistry routeRegistry) {
        this.routeRegistry = routeRegistry;
    }

    public HttpResponse handle(HttpRequest request) {
        RouteRegistry.Handler handler = routeRegistry.get(request.getPath());
        if (handler == null) {
            return HttpResponse.notFound(request.getPath());
        }
        try {
            Object[] args = buildArguments(handler.getMethod(), request);
            Object result = handler.getMethod().invoke(handler.getController(), args);
            String body = result != null ? result.toString() : "";
            return HttpResponse.ok(body);
        } catch (IllegalAccessException | InvocationTargetException e) {
            return HttpResponse.internalError("Error invoking handler: " + e.getMessage());
        }
    }

    private Object[] buildArguments(Method method, HttpRequest request) {
        Parameter[] parameters = method.getParameters();
        Object[] args = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            RequestParam requestParam = findRequestParam(parameter.getAnnotations());
            if (requestParam != null) {
                String raw = request.getQueryParam(requestParam.value());
                if (raw == null || raw.isEmpty()) {
                    raw = requestParam.defaultValue();
                }
                args[i] = convert(raw, parameter.getType());
            } else {
                // unsupported parameter configuration
                args[i] = null;
            }
        }
        return args;
    }

    private RequestParam findRequestParam(Annotation[] annotations) {
        for (Annotation a : annotations) {
            if (a instanceof RequestParam) {
                return (RequestParam) a;
            }
        }
        return null;
    }

    private Object convert(String value, Class<?> type) {
        if (type.equals(String.class)) {
            return value;
        }
        if ((type.equals(int.class) || type.equals(Integer.class)) && !value.isEmpty()) {
            return Integer.parseInt(value);
        }
        if ((type.equals(long.class) || type.equals(Long.class)) && !value.isEmpty()) {
            return Long.parseLong(value);
        }
        if ((type.equals(double.class) || type.equals(Double.class)) && !value.isEmpty()) {
            return Double.parseDouble(value);
        }
        return null;
    }
}
