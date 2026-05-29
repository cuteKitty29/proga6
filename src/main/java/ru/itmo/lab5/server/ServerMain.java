package ru.itmo.lab5.server;

import java.nio.file.Path;
import ru.itmo.lab5.app.AppConstants;
import ru.itmo.lab5.exception.StorageException;
import ru.itmo.lab5.io.Console;
import ru.itmo.lab5.manager.CollectionManager;
import ru.itmo.lab5.manager.IdGenerator;
import ru.itmo.lab5.storage.DragonXmlManager;
import ru.itmo.lab5.storage.LoadResult;

/**
 * Server entry point.
 */
public final class ServerMain {
    private static final int DEFAULT_PORT = 6789;

    private ServerMain() {
    }

    public static void main(String[] args) {
        Console console = new Console(System.out, System.err);
        int port = parsePort(args);
        String fileName = System.getenv(AppConstants.ENV_FILE_VARIABLE);

        if (fileName == null || fileName.isBlank()) {
            console.error("Не задана переменная окружения " + AppConstants.ENV_FILE_VARIABLE + ".");
            console.error("Пример: DRAGON_FILE=/path/to/dragons.xml");
            return;
        }

        Path storagePath = Path.of(fileName).toAbsolutePath().normalize();
        CollectionManager collectionManager = new CollectionManager();
        IdGenerator idGenerator = new IdGenerator();
        DragonXmlManager dragonXmlManager = new DragonXmlManager();

        try {
            LoadResult loadResult = dragonXmlManager.load(storagePath);
            collectionManager.load(loadResult.getDragons());
            idGenerator.initialize(loadResult.getDragons());
            loadResult.getWarnings().forEach(console::warning);
            console.println("Коллекция загружена. Элементов: " + collectionManager.size());
        } catch (StorageException e) {
            console.error("Не удалось загрузить коллекцию: " + e.getMessage());
            console.warning("Сервер продолжит работу с пустой коллекцией.");
            idGenerator.initialize(collectionManager.getSnapshot());
        }

        ServerApplication application = new ServerApplication(
                port,
                collectionManager,
                idGenerator,
                dragonXmlManager,
                storagePath,
                console
        );
        application.run();
    }

    private static int parsePort(String[] args) {
        if (args.length == 0) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            return DEFAULT_PORT;
        }
    }
}
