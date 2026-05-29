package ru.itmo.lab5.server;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import ru.itmo.lab5.common.response.Response;
import ru.itmo.lab5.common.serialization.Serializer;

/**
 * Sends serialized responses through output streams.
 */
public class ServerResponseSender {
    public void send(Socket socket, Response response) throws IOException {
        byte[] data = Serializer.serialize(response);
        DataOutputStream output = new DataOutputStream(socket.getOutputStream());
        output.writeInt(data.length);
        output.write(data);
        output.flush();
    }
}
