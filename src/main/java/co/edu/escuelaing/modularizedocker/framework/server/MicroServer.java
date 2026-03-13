package co.edu.escuelaing.modularizedocker.framework.server;

import co.edu.escuelaing.modularizedocker.framework.annotations.GetMapping;
import co.edu.escuelaing.modularizedocker.framework.annotations.RestController;
import co.edu.escuelaing.modularizedocker.framework.http.HttpRequest;
import co.edu.escuelaing.modularizedocker.framework.http.HttpResponse;
import co.edu.escuelaing.modularizedocker.framework.routing.RequestHandler;
import co.edu.escuelaing.modularizedocker.framework.routing.RouteRegistry;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight HTTP server using a custom IoC container, threads and a graceful shutdown hook.
 */
public class MicroServer {

    private final int port;
    private final RouteRegistry routeRegistry = new RouteRegistry();
    private final RequestHandler requestHandler = new RequestHandler(routeRegistry);
    private final ExecutorService executor = Executors.newFixedThreadPool(16);

    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public MicroServer(int port) {
        this.port = port;
    }

    /**
     * Registers all @GetMapping methods of the given controller instance.
     */
    public void registerController(Object controller) {
        Class<?> type = controller.getClass();
        if (!type.isAnnotationPresent(RestController.class)) {
            throw new IllegalArgumentException("Controller must be annotated with @RestController: " + type.getName());
        }
        for (Method method : type.getDeclaredMethods()) {
            GetMapping mapping = method.getAnnotation(GetMapping.class);
            if (mapping != null) {
                String path = normalizePath(mapping.value());
                routeRegistry.register(path, controller, method);
            }
        }
    }

    private String normalizePath(String value) {
        Objects.requireNonNull(value, "path");
        if (!value.startsWith("/")) {
            return "/" + value;
        }
        return value;
    }

    public void start() throws IOException {
        int effectivePort = port > 0 ? port : getPortFromEnv();
        serverSocket = new ServerSocket(effectivePort);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            stop();
        }));

        System.out.println("MicroServer listening on port " + effectivePort);

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                executor.submit(() -> handleClient(clientSocket));
            } catch (IOException e) {
                if (!running) {
                    // we are shutting down; exit loop
                    break;
                }
            }
        }

        System.out.println("MicroServer stopped.");
    }

    /**
     * Stops the server gracefully by ending the accept loop and shutting down the executor.
     */
    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
                // Closing an already closing socket is safe to ignore during shutdown.
            }
        }
        executor.shutdown();
    }

    private int getPortFromEnv() {
        String envPort = System.getenv("PORT");
        if (envPort != null) {
            try {
                return Integer.parseInt(envPort);
            } catch (NumberFormatException ignored) {
                // Fall back to default port when PORT is not a valid integer.
            }
        }
        return 6000;
    }

    private void handleClient(Socket clientSocket) {
        try (Socket socket = clientSocket;
             InputStream in = socket.getInputStream();
             OutputStream out = socket.getOutputStream()) {

            HttpRequest request = HttpRequest.parse(in);
            HttpResponse response = requestHandler.handle(request);
            out.write(response.toBytes());
            out.flush();
        } catch (IOException e) {
            // ignore broken connections; server keeps running
        }
    }
}
