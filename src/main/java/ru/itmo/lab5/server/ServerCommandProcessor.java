package ru.itmo.lab5.server;

import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import ru.itmo.lab5.common.dto.DragonPayload;
import ru.itmo.lab5.common.request.CommandRequest;
import ru.itmo.lab5.common.response.Response;
import ru.itmo.lab5.exception.ValidationException;
import ru.itmo.lab5.manager.CollectionManager;
import ru.itmo.lab5.manager.IdGenerator;
import ru.itmo.lab5.model.Dragon;
import ru.itmo.lab5.model.DragonHead;

/**
 * Executes received object commands on the server collection.
 */
public class ServerCommandProcessor {
    private final CollectionManager collectionManager;
    private final IdGenerator idGenerator;
    private final Path storagePath;

    public ServerCommandProcessor(CollectionManager collectionManager, IdGenerator idGenerator, Path storagePath) {
        this.collectionManager = collectionManager;
        this.idGenerator = idGenerator;
        this.storagePath = storagePath;
    }

    public Response process(CommandRequest request) {
        if (request == null || request.getType() == null) {
            return Response.error("Пустой или некорректный запрос.");
        }
        try {
            return switch (request.getType()) {
                case INFO -> processInfo();
                case SHOW -> processShow();
                case ADD -> processAdd(request);
                case UPDATE -> processUpdate(request);
                case REMOVE_BY_ID -> processRemoveById(request);
                case CLEAR -> processClear();
                case HEAD -> processHead();
                case REMOVE_HEAD -> processRemoveHead();
                case ADD_IF_MIN -> processAddIfMin(request);
                case SUM_OF_AGE -> Response.ok("Сумма age: " + collectionManager.sumOfAge());
                case COUNT_GREATER_THAN_AGE -> processCountGreaterThanAge(request);
                case PRINT_FIELD_DESCENDING_HEAD -> processPrintFieldDescendingHead();
            };
        } catch (ValidationException | IllegalArgumentException e) {
            return Response.error(e.getMessage());
        } catch (Exception e) {
            return Response.error("Внутренняя ошибка сервера: " + e.getMessage());
        }
    }

    private Response processInfo() {
        String message = "Тип коллекции: " + collectionManager.getCollectionType() + "\n"
                + "Дата инициализации: " + collectionManager.getInitializationTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "\n"
                + "Количество элементов: " + collectionManager.size() + "\n"
                + "Файл хранения: " + storagePath.toAbsolutePath();
        return Response.ok(message);
    }

    private Response processShow() {
        List<Dragon> dragons = collectionManager.getSortedView();
        if (dragons.isEmpty()) {
            return Response.ok("Коллекция пуста.");
        }
        return Response.ok("Элементы коллекции:", dragons);
    }

    private Response processAdd(CommandRequest request) throws ValidationException {
        Dragon dragon = createDragon(idGenerator.nextId(), new Date(), requirePayload(request));
        collectionManager.add(dragon);
        return Response.ok("Элемент успешно добавлен. id=" + dragon.getId());
    }

    private Response processUpdate(CommandRequest request) throws ValidationException {
        int id = requireId(request);
        Dragon oldDragon = collectionManager.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Элемент с id=" + id + " не найден."));
        Dragon updated = createDragon(oldDragon.getId(), oldDragon.getCreationDate(), requirePayload(request));
        collectionManager.updateById(id, updated);
        return Response.ok("Элемент с id=" + id + " обновлён.");
    }

    private Response processRemoveById(CommandRequest request) {
        int id = requireId(request);
        boolean removed = collectionManager.removeById(id);
        if (removed) {
            return Response.ok("Элемент с id=" + id + " удалён.");
        }
        return Response.ok("Элемент с id=" + id + " не найден.");
    }

    private Response processClear() {
        collectionManager.clear();
        return Response.ok("Коллекция очищена.");
    }

    private Response processHead() {
        return collectionManager.head()
                .map(dragon -> Response.ok("Первый элемент коллекции:", List.of(dragon)))
                .orElseGet(() -> Response.ok("Коллекция пуста."));
    }

    private Response processRemoveHead() {
        return collectionManager.removeHead()
                .map(dragon -> Response.ok("Удалён первый элемент:", List.of(dragon)))
                .orElseGet(() -> Response.ok("Коллекция пуста."));
    }

    private Response processAddIfMin(CommandRequest request) throws ValidationException {
        Dragon dragon = createDragon(idGenerator.nextId(), new Date(), requirePayload(request));
        boolean added = collectionManager.addIfMin(dragon);
        if (added) {
            return Response.ok("Элемент добавлен. id=" + dragon.getId());
        }
        return Response.ok("Элемент не был добавлен, потому что он не меньше текущего минимального.");
    }

    private Response processCountGreaterThanAge(CommandRequest request) {
        if (request.getAge() == null) {
            throw new IllegalArgumentException("Нужно указать age.");
        }
        long count = collectionManager.countGreaterThanAge(request.getAge());
        return Response.ok("Количество элементов: " + count);
    }

    private Response processPrintFieldDescendingHead() {
        List<DragonHead> heads = collectionManager.getHeadsDescending();
        if (heads.isEmpty()) {
            return Response.ok("Подходящих значений head нет.");
        }
        String text = heads.stream()
                .map(DragonHead::toString)
                .collect(Collectors.joining("\n"));
        return Response.ok(text);
    }

    private Dragon createDragon(int id, Date creationDate, DragonPayload payload) throws ValidationException {
        return new Dragon(
                id,
                payload.getName(),
                payload.getCoordinates(),
                creationDate,
                payload.getAge(),
                payload.getColor(),
                payload.getType(),
                payload.getCharacter(),
                payload.getHead()
        );
    }

    private DragonPayload requirePayload(CommandRequest request) {
        if (request.getDragonPayload() == null) {
            throw new IllegalArgumentException("Для команды нужен объект Dragon.");
        }
        return request.getDragonPayload();
    }

    private int requireId(CommandRequest request) {
        if (request.getId() == null) {
            throw new IllegalArgumentException("Нужно указать id.");
        }
        return request.getId();
    }
}
