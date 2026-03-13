package co.edu.escuelaing.modularizedocker;

import co.edu.escuelaing.modularizedocker.app.controllers.HelloController;
import co.edu.escuelaing.modularizedocker.framework.server.MicroServer;

/**
 * Entry point for running the custom IoC-based HTTP server.
 */
public class MicroServerApplication {

    public static void main(String[] args) throws Exception {
        MicroServer server = new MicroServer(0); // 0 means: read from PORT env, default 6000
        server.registerController(new HelloController());
        server.start();
    }
}
