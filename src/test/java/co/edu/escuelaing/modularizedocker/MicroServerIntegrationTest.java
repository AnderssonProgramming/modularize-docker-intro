package co.edu.escuelaing.modularizedocker;

import co.edu.escuelaing.modularizedocker.app.controllers.HelloController;
import co.edu.escuelaing.modularizedocker.framework.server.MicroServer;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.locks.LockSupport;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MicroServerIntegrationTest {

    @Test
    void servesRequestConcurrentlyReadyAndCanStopGracefully() throws Exception {
        int port = findFreePort();

        MicroServer server = new MicroServer(port);
        server.registerController(new HelloController());

        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (IOException ignored) {
                // The server socket is expected to throw when stop() closes it.
            }
        });
        serverThread.start();

        waitUntilServerAcceptsConnections(port);

        String response = call(port, "GET /greeting?name=Bob HTTP/1.1\r\nHost: localhost\r\n\r\n");
        assertTrue(response.contains("200 OK"));
        assertTrue(response.contains("Bob"));

        server.stop();
        serverThread.join(2000);
        assertTrue(!serverThread.isAlive(), "Server thread should stop after graceful shutdown");
    }

    private static int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static String call(int port, String request) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            OutputStream out = socket.getOutputStream();
            out.write(request.getBytes(StandardCharsets.UTF_8));
            out.flush();

            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        }
    }

    private static void waitUntilServerAcceptsConnections(int port) {
        int attempts = 20;
        for (int i = 0; i < attempts; i++) {
            try (Socket ignored = new Socket("127.0.0.1", port)) {
                return;
            } catch (IOException ex) {
                LockSupport.parkNanos(50_000_000L);
            }
        }
        throw new IllegalStateException("Server did not become ready in time");
    }
}
