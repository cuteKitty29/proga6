package ru.itmo.lab5.server;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;
import ru.itmo.lab5.common.protocol.Protocol;
import ru.itmo.lab5.common.request.CommandRequest;
import ru.itmo.lab5.common.serialization.Serializer;

/**
 * Reads serialized requests from a socket using input streams.
 */
public class ServerRequestReader {
    public CommandRequest read(Socket socket) throws IOException, ClassNotFoundException {
        DataInputStream input = new DataInputStream(socket.getInputStream());
        int length = input.readInt();
        Protocol.validateLength(length);
        byte[] data = input.readNBytes(length);
        if (data.length != length) {
            throw new IOException("Получен неполный запрос.");
        }
        Object object = Serializer.deserialize(data);
        if (!(object instanceof CommandRequest request)) {
            throw new IOException("Полученный объект не является CommandRequest.");
        }
        return request;
    }
}
