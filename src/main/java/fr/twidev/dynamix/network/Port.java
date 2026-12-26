package fr.twidev.dynamix.network;

import fr.twidev.dynamix.common.DynamixException;

/**
 * A TCP port.
 *
 * @param number number of the port, between 1 and 65535
 */
public record Port(int number) {

    /** Port of SSH. */
    public static final Port SSH = new Port(22);
    /** Port of Redis. */
    public static final Port REDIS = new Port(6379);

    private static final int MAX = 65_535;

    /**
     * Checks that the number is a valid port.
     *
     * @param number number of the port, between 1 and 65535
     * @throws DynamixException if the number is not between 1 and 65535
     */
    public Port {
        if (number < 1 || number > MAX) {
            throw new DynamixException("A port is between 1 and " + MAX + ", not " + number);
        }
    }

    @Override
    public String toString() {
        return String.valueOf(number);
    }
}
