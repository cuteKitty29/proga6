package ru.itmo.lab5.client;

import java.io.IOException;
import ru.itmo.lab5.app.ApplicationRuntime;
import ru.itmo.lab5.common.dto.DragonPayload;
import ru.itmo.lab5.common.request.CommandRequest;
import ru.itmo.lab5.common.request.CommandType;
import ru.itmo.lab5.exception.InputCancelledException;
import ru.itmo.lab5.exception.ScriptRecursionException;
import ru.itmo.lab5.io.Console;
import ru.itmo.lab5.io.DragonAsker;
import ru.itmo.lab5.io.InputManager;

/**
 * Parses client-side text commands into object requests.
 */
public class ClientCommandParser {
    private final InputManager inputManager;
    private final DragonAsker dragonAsker;
    private final Console console;
    private final ApplicationRuntime runtime;

    public ClientCommandParser(
            InputManager inputManager,
            DragonAsker dragonAsker,
            Console console,
            ApplicationRuntime runtime
    ) {
        this.inputManager = inputManager;
        this.dragonAsker = dragonAsker;
        this.console = console;
        this.runtime = runtime;
    }

    public ParseResult parse(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = line.trim().split("\\s+", 2);
        String command = parts[0];
        String arguments = parts.length > 1 ? parts[1].trim() : "";

        try {
            return switch (command) {
                case "help" -> new ParseResult(null, helpText());
                case "info" -> new ParseResult(CommandRequest.simple(CommandType.INFO), null);
                case "show" -> new ParseResult(CommandRequest.simple(CommandType.SHOW), null);
                case "add" -> parseDragonCommand(CommandType.ADD);
                case "update" -> parseUpdate(arguments);
                case "remove_by_id" -> new ParseResult(CommandRequest.withId(CommandType.REMOVE_BY_ID, parseInt(arguments, "id")), null);
                case "clear" -> new ParseResult(CommandRequest.simple(CommandType.CLEAR), null);
                case "execute_script" -> parseExecuteScript(arguments);
                case "exit" -> parseExit();
                case "head" -> new ParseResult(CommandRequest.simple(CommandType.HEAD), null);
                case "remove_head" -> new ParseResult(CommandRequest.simple(CommandType.REMOVE_HEAD), null);
                case "add_if_min" -> parseDragonCommand(CommandType.ADD_IF_MIN);
                case "sum_of_age" -> new ParseResult(CommandRequest.simple(CommandType.SUM_OF_AGE), null);
                case "count_greater_than_age" -> new ParseResult(
                        CommandRequest.withAge(CommandType.COUNT_GREATER_THAN_AGE, parseLong(arguments, "age")), null);
                case "print_field_descending_head" -> new ParseResult(
                        CommandRequest.simple(CommandType.PRINT_FIELD_DESCENDING_HEAD), null);
                case "save" -> new ParseResult(null, "Команда save недоступна на клиенте.");
                default -> new ParseResult(null, "Неизвестная команда: " + command + ". Введите help для списка команд.");
            };
        } catch (IllegalArgumentException | InputCancelledException e) {
            if (inputManager.isInteractiveMode()) {
                return new ParseResult(null, "Ошибка ввода: " + e.getMessage());
            }
            console.error("Ошибка в скрипте (" + inputManager.getCurrentSourceName() + "): " + e.getMessage());
            return null;
        }
    }

    private ParseResult parseDragonCommand(CommandType type) throws InputCancelledException {
        DragonPayload payload = dragonAsker.askDragonPayload();
        return new ParseResult(CommandRequest.withPayload(type, payload), null);
    }

    private ParseResult parseUpdate(String arguments) throws InputCancelledException {
        int id = parseInt(arguments, "id");
        DragonPayload payload = dragonAsker.askDragonPayload();
        return new ParseResult(CommandRequest.update(id, payload), null);
    }

    private ParseResult parseExecuteScript(String arguments) {
        if (arguments == null || arguments.isBlank()) {
            throw new IllegalArgumentException("Нужно указать имя файла скрипта.");
        }
        try {
            inputManager.pushScript(arguments.trim());
            return new ParseResult(null, "Скрипт подключён: " + arguments.trim());
        } catch (ScriptRecursionException e) {
            return new ParseResult(null, e.getMessage());
        } catch (IOException e) {
            return new ParseResult(null, "Не удалось открыть скрипт: " + e.getMessage());
        }
    }

    private ParseResult parseExit() {
        runtime.stop();
        return new ParseResult(null, "Завершение клиента.");
    }

    private int parseInt(String raw, String fieldName) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Нужно указать " + fieldName + ".");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " должен быть целым числом.");
        }
    }

    private long parseLong(String raw, String fieldName) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Нужно указать " + fieldName + ".");
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " должен быть целым числом long.");
        }
    }

    private String helpText() {
        return "Доступные команды:\n"
                + "help : вывести справку\n"
                + "info : вывести информацию о коллекции\n"
                + "show : вывести элементы коллекции\n"
                + "add {element} : добавить элемент\n"
                + "update id {element} : обновить элемент по id\n"
                + "remove_by_id id : удалить элемент по id\n"
                + "clear : очистить коллекцию\n"
                + "execute_script file_name : выполнить скрипт на клиенте\n"
                + "exit : завершить клиент\n"
                + "head : вывести первый элемент коллекции\n"
                + "remove_head : вывести и удалить первый элемент\n"
                + "add_if_min {element} : добавить элемент, если он меньше минимального\n"
                + "sum_of_age : вывести сумму age\n"
                + "count_greater_than_age age : вывести количество элементов с age больше заданного\n"
                + "print_field_descending_head : вывести head по убыванию";
    }

    public record ParseResult(CommandRequest request, String localMessage) {
    }
}
