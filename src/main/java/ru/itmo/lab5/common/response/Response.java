package ru.itmo.lab5.common.response;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import ru.itmo.lab5.model.Dragon;

/**
 * Object response sent from server to client.
 */
public class Response implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final ResponseStatus status;
    private final String message;
    private final List<Dragon> dragons;
    private final Object data;

    public Response(ResponseStatus status, String message, List<Dragon> dragons, Object data) {
        this.status = status;
        this.message = message;
        this.dragons = dragons;
        this.data = data;
    }

    public static Response ok(String message) {
        return new Response(ResponseStatus.OK, message, null, null);
    }

    public static Response ok(String message, List<Dragon> dragons) {
        return new Response(ResponseStatus.OK, message, dragons, null);
    }

    public static Response okData(String message, Object data) {
        return new Response(ResponseStatus.OK, message, null, data);
    }

    public static Response error(String message) {
        return new Response(ResponseStatus.ERROR, message, null, null);
    }

    public ResponseStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<Dragon> getDragons() {
        return dragons;
    }

    public Object getData() {
        return data;
    }
}
