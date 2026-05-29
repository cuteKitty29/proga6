package ru.itmo.lab5.client;

import java.io.IOException;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.NoRouteToHostException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import ru.itmo.lab5.common.protocol.Protocol;
import ru.itmo.lab5.common.request.CommandRequest;
import ru.itmo.lab5.common.response.Response;
import ru.itmo.lab5.common.serialization.Serializer;

/**
 * Sends one request through a non-blocking SocketChannel and waits for one response.
 */
public class ClientNetworkManager {
    private static final long CONNECT_TIMEOUT_MILLIS = 3000;
    private static final long IO_TIMEOUT_MILLIS = 5000;
    private static final long SLEEP_MILLIS = 20;

    private final String host;
    private final int port;

    public ClientNetworkManager(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public Response send(CommandRequest request) {
        try (SocketChannel channel = SocketChannel.open()) {
            channel.configureBlocking(false);
            connect(channel);
            writePacket(channel, Serializer.serialize(request));
            byte[] answer = readPacket(channel);
            Object object = Serializer.deserialize(answer);
            if (object instanceof Response response) {
                return response;
            }
            return Response.error("Сервер вернул объект неизвестного типа.");
        } catch (ConnectException | NoRouteToHostException e) {
            return Response.error("Сервер временно недоступен. Проверьте, что сервер запущен, и повторите команду.");
        } catch (IOException e) {
            return Response.error("Ошибка сетевого обмена. Сервер временно недоступен или закрыл соединение.");
        } catch (ClassNotFoundException | IllegalArgumentException e) {
            return Response.error("Не удалось прочитать ответ сервера: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Response.error("Операция была прервана.");
        }
    }

    private void connect(SocketChannel channel) throws IOException, InterruptedException {
        channel.connect(new InetSocketAddress(host, port));
        long deadline = System.currentTimeMillis() + CONNECT_TIMEOUT_MILLIS;
        while (!channel.finishConnect()) {
            checkTimeout(deadline, "Не удалось подключиться к серверу за отведённое время.");
            Thread.sleep(SLEEP_MILLIS);
        }
    }

    private void writePacket(SocketChannel channel, byte[] data) throws IOException, InterruptedException {
        ByteBuffer buffer = Protocol.packet(data);
        long deadline = System.currentTimeMillis() + IO_TIMEOUT_MILLIS;
        while (buffer.hasRemaining()) {
            int written = channel.write(buffer);
            if (written == 0) {
                checkTimeout(deadline, "Не удалось отправить запрос за отведённое время.");
                Thread.sleep(SLEEP_MILLIS);
            } else {
                deadline = System.currentTimeMillis() + IO_TIMEOUT_MILLIS;
            }
        }
    }

    private byte[] readPacket(SocketChannel channel) throws IOException, InterruptedException {
        ByteBuffer lengthBuffer = ByteBuffer.allocate(Protocol.INT_BYTES);
        readFully(channel, lengthBuffer);
        lengthBuffer.flip();
        int length = lengthBuffer.getInt();
        Protocol.validateLength(length);

        ByteBuffer bodyBuffer = ByteBuffer.allocate(length);
        readFully(channel, bodyBuffer);
        return bodyBuffer.array();
    }

    private void readFully(SocketChannel channel, ByteBuffer buffer) throws IOException, InterruptedException {
        long deadline = System.currentTimeMillis() + IO_TIMEOUT_MILLIS;
        while (buffer.hasRemaining()) {
            int read = channel.read(buffer);
            if (read < 0) {
                throw new IOException("Соединение закрыто до получения полного ответа.");
            }
            if (read == 0) {
                checkTimeout(deadline, "Не удалось получить ответ за отведённое время.");
                Thread.sleep(SLEEP_MILLIS);
            } else {
                deadline = System.currentTimeMillis() + IO_TIMEOUT_MILLIS;
            }
        }
    }

    private void checkTimeout(long deadline, String message) throws IOException {
        if (System.currentTimeMillis() > deadline) {
            throw new IOException(message);
        }
    }
}
