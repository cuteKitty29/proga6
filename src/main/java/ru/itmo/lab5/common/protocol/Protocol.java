package ru.itmo.lab5.common.protocol;

import java.nio.ByteBuffer;

/**
 * Length-prefix protocol helpers.
 */
public final class Protocol {
    public static final int INT_BYTES = Integer.BYTES;
    public static final int MAX_PACKET_SIZE = 16 * 1024 * 1024;

    private Protocol() {
    }

    public static ByteBuffer packet(byte[] data) {
        ByteBuffer buffer = ByteBuffer.allocate(INT_BYTES + data.length);
        buffer.putInt(data.length);
        buffer.put(data);
        buffer.flip();
        return buffer;
    }

    public static void validateLength(int length) {
        if (length <= 0 || length > MAX_PACKET_SIZE) {
            throw new IllegalArgumentException("Некорректная длина пакета: " + length);
        }
    }
}
