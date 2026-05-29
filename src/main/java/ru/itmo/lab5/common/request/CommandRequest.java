package ru.itmo.lab5.common.request;

import java.io.Serial;
import java.io.Serializable;
import ru.itmo.lab5.common.dto.DragonPayload;

/**
 * Object command request sent from client to server.
 */
public class CommandRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final CommandType type;
    private final Integer id;
    private final Long age;
    private final DragonPayload dragonPayload;

    public CommandRequest(CommandType type, Integer id, Long age, DragonPayload dragonPayload) {
        this.type = type;
        this.id = id;
        this.age = age;
        this.dragonPayload = dragonPayload;
    }

    public static CommandRequest simple(CommandType type) {
        return new CommandRequest(type, null, null, null);
    }

    public static CommandRequest withId(CommandType type, int id) {
        return new CommandRequest(type, id, null, null);
    }

    public static CommandRequest withAge(CommandType type, long age) {
        return new CommandRequest(type, null, age, null);
    }

    public static CommandRequest withPayload(CommandType type, DragonPayload payload) {
        return new CommandRequest(type, null, null, payload);
    }

    public static CommandRequest update(int id, DragonPayload payload) {
        return new CommandRequest(CommandType.UPDATE, id, null, payload);
    }

    public CommandType getType() {
        return type;
    }

    public Integer getId() {
        return id;
    }

    public Long getAge() {
        return age;
    }

    public DragonPayload getDragonPayload() {
        return dragonPayload;
    }
}
