package ru.itmo.lab5.client;

import ru.itmo.lab5.app.ApplicationRuntime;
import ru.itmo.lab5.common.request.CommandRequest;
import ru.itmo.lab5.common.response.Response;
import ru.itmo.lab5.io.Console;
import ru.itmo.lab5.io.DragonAsker;
import ru.itmo.lab5.io.InputManager;

/**
 * Main interactive client loop.
 */
public class ClientApplication {
    private final Console console;
    private final InputManager inputManager;
    private final ClientCommandParser parser;
    private final ClientNetworkManager networkManager;
    private final ClientResponseHandler responseHandler;
    private final ApplicationRuntime runtime = new ApplicationRuntime();

    public ClientApplication(String host, int port, Console console, InputManager inputManager) {
        this.console = console;
        this.inputManager = inputManager;
        DragonAsker dragonAsker = new DragonAsker(inputManager, console);
        this.parser = new ClientCommandParser(inputManager, dragonAsker, console, runtime);
        this.networkManager = new ClientNetworkManager(host, port);
        this.responseHandler = new ClientResponseHandler(console);
    }

    public void run() {
        console.println("Клиент запущен. Введите help для списка команд.");
        while (runtime.isRunning()) {
            if (inputManager.isInteractiveMode()) {
                console.print("> ");
            }
            String line = inputManager.readCommandLine();
            if (line == null) {
                break;
            }
            ClientCommandParser.ParseResult parseResult = parser.parse(line);
            if (parseResult == null) {
                continue;
            }
            if (parseResult.localMessage() != null && !parseResult.localMessage().isBlank()) {
                console.println(parseResult.localMessage());
            }
            CommandRequest request = parseResult.request();
            if (request == null) {
                continue;
            }
            Response response = networkManager.send(request);
            responseHandler.handle(response);
        }
        console.println("Клиент завершил работу.");
    }
}
