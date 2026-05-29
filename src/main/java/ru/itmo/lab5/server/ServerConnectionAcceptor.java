package ru.itmo.lab5.server;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

/**
 * Accepts TCP client connections.
 */
public class ServerConnectionAcceptor implements Closeable {
    private static final int ACCEPT_TIMEOUT_MILLIS = 300;

    private final ServerSocket serverSocket;

    public ServerConnectionAcceptor(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
        this.serverSocket.setSoTimeout(ACCEPT_TIMEOUT_MILLIS);
    }

    public Socket acceptIfAvailable() throws IOException {
        try {
            return serverSocket.accept();
        } catch (SocketTimeoutException e) {
            return null;
        }
    }

    @Override
    public void close() throws IOException {
        serverSocket.close();
    }
}
