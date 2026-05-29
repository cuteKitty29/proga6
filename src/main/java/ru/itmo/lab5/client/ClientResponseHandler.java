package ru.itmo.lab5.client;

import ru.itmo.lab5.common.response.Response;
import ru.itmo.lab5.common.response.ResponseStatus;
import ru.itmo.lab5.io.Console;
import ru.itmo.lab5.model.Dragon;

/**
 * Prints server responses.
 */
public class ClientResponseHandler {
    private final Console console;

    public ClientResponseHandler(Console console) {
        this.console = console;
    }

    public void handle(Response response) {
        if (response == null) {
            console.error("Ответ от сервера отсутствует.");
            return;
        }
        if (response.getStatus() == ResponseStatus.ERROR) {
            console.error(response.getMessage());
            return;
        }
        if (response.getMessage() != null && !response.getMessage().isBlank()) {
            console.println(response.getMessage());
        }
        if (response.getDragons() != null) {
            for (Dragon dragon : response.getDragons()) {
                console.println(dragon.toString());
            }
        }
        if (response.getData() != null) {
            console.println(response.getData().toString());
        }
    }
}
