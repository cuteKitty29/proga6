package ru.itmo.lab5.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import ru.itmo.lab5.app.AppConstants;

/**
 * Reads server commands without blocking the single server thread for a long time.
 */
public class ServerConsoleHandler {
    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, AppConstants.DEFAULT_CHARSET));

    public String readCommandIfAvailable() {
        try {
            if (reader.ready()) {
                return reader.readLine();
            }
        } catch (IOException e) {
            return null;
        }
        return null;
    }
}
