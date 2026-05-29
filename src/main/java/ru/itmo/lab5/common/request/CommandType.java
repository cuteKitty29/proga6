package ru.itmo.lab5.common.request;

import java.io.Serializable;

/**
 * Types of commands that can be sent from client to server.
 */
public enum CommandType implements Serializable {
    INFO,
    SHOW,
    ADD,
    UPDATE,
    REMOVE_BY_ID,
    CLEAR,
    HEAD,
    REMOVE_HEAD,
    ADD_IF_MIN,
    SUM_OF_AGE,
    COUNT_GREATER_THAN_AGE,
    PRINT_FIELD_DESCENDING_HEAD
}
