package ru.itmo.lab5.server;

import java.io.IOException;
import java.net.Socket;
import java.nio.file.Path;
import ru.itmo.lab5.app.ApplicationRuntime;
import ru.itmo.lab5.common.request.CommandRequest;
import ru.itmo.lab5.common.response.Response;
import ru.itmo.lab5.exception.StorageException;
import ru.itmo.lab5.io.Console;
import ru.itmo.lab5.manager.CollectionManager;
import ru.itmo.lab5.manager.IdGenerator;
import ru.itmo.lab5.storage.DragonXmlManager;

/**
 * Single-threaded server loop.
 */
public class ServerApplication {
    private final int port;
    private final CollectionManager collectionManager;
    private final DragonXmlManager dragonXmlManager;
    private final Path storagePath;
    private final Console console;
    private final ServerRequestReader requestReader = new ServerRequestReader();
    private final ServerResponseSender responseSender = new ServerResponseSender();
    private final ServerCommandProcessor commandProcessor;
    private final ServerConsoleHandler consoleHandler = new ServerConsoleHandler();
    private final ApplicationRuntime runtime = new ApplicationRuntime();

    public ServerApplication(
            int port,
            CollectionManager collectionManager,
            IdGenerator idGenerator,
            DragonXmlManager dragonXmlManager,
            Path storagePath,
            Console console
    ) {
        this.port = port;
        this.collectionManager = collectionManager;
        this.dragonXmlManager = dragonXmlManager;
        this.storagePath = storagePath;
        this.console = console;
        this.commandProcessor = new ServerCommandProcessor(collectionManager, idGenerator, storagePath);
    }

    public void run() {
        console.println("Сервер запускается на порту " + port + ". Серверные команды: save, exit.");
        try (ServerConnectionAcceptor acceptor = new ServerConnectionAcceptor(port)) {
            while (runtime.isRunning()) {
                processServerConsoleCommand();
                Socket socket = acceptor.acceptIfAvailable();
                if (socket != null) {
                    processClient(socket);
                }
            }
        } catch (IOException e) {
            console.error("Ошибка работы сервера: " + e.getMessage());
        } finally {
            saveOnShutdown();
        }
        console.println("Сервер завершил работу.");
    }

    private void processClient(Socket socket) {
        try (Socket clientSocket = socket) {
            CommandRequest request = requestReader.read(clientSocket);
            Response response = commandProcessor.process(request);
            responseSender.send(clientSocket, response);
        } catch (Exception e) {
            console.error("Ошибка обработки клиента: " + e.getMessage());
            try {
                responseSender.send(socket, Response.error("Ошибка обработки запроса: " + e.getMessage()));
            } catch (Exception ignored) {
                // client connection can already be closed
            }
        }
    }

    private void processServerConsoleCommand() {
        String command = consoleHandler.readCommandIfAvailable();
        if (command == null) {
            return;
        }
        switch (command.trim()) {
            case "" -> {
            }
            case "save" -> saveNow();
            case "exit" -> runtime.stop();
            default -> console.error("Неизвестная серверная команда: " + command + ". Доступно: save, exit.");
        }
    }

    private void saveNow() {
        try {
            dragonXmlManager.save(storagePath, collectionManager.getSnapshot());
            console.println("Коллекция сохранена в файл.");
        } catch (StorageException e) {
            console.error("Не удалось сохранить коллекцию: " + e.getMessage());
        }
    }

    private void saveOnShutdown() {
        try {
            dragonXmlManager.save(storagePath, collectionManager.getSnapshot());
            console.println("Коллекция сохранена при завершении сервера.");
        } catch (StorageException e) {
            console.error("Не удалось сохранить коллекцию при завершении: " + e.getMessage());
        }
    }
}
