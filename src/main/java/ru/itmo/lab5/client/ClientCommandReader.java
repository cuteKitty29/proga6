package ru.itmo.lab5.client;

import ru.itmo.lab5.io.InputManager;

/**
 * Small wrapper for reading client commands.
 */
public class ClientCommandReader {
    private final InputManager inputManager;

    public ClientCommandReader(InputManager inputManager) {
        this.inputManager = inputManager;
    }

    public String readLine() {
        return inputManager.readCommandLine();
    }
}
