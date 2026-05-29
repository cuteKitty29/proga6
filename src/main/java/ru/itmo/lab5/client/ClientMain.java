package ru.itmo.lab5.client;

import ru.itmo.lab5.io.Console;
import ru.itmo.lab5.io.InputManager;

/**
 * Client entry point.
 */
public final class ClientMain {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 6789;

    private ClientMain() {
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = parsePort(args);
        Console console = new Console(System.out, System.err);

        try (InputManager inputManager = new InputManager(console)) {
            ClientApplication application = new ClientApplication(host, port, console, inputManager);
            application.run();
        }
    }

    private static int parsePort(String[] args) {
        if (args.length < 2) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            return DEFAULT_PORT;
        }
    }
}
