package fr.twidev.dynamix.network;

import fr.twidev.dynamix.common.DynamixException;

import java.util.regex.Pattern;

/**
 * An IPv4 address.
 *
 * @param bits the 32 bits of the address
 */
public record Ipv4Address(int bits) {

    /** Stands for every address of the machine. */
    public static final Ipv4Address ANY = new Ipv4Address(0);

    private static final String BYTE = "(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)";
    private static final Pattern FORMAT = Pattern.compile(BYTE + "(\\." + BYTE + "){3}");
    private static final int BYTE_MASK = 0xFF;

    /**
     * Reads an address in dotted notation. Host names are refused, so there is never a DNS lookup.
     *
     * @param text address such as {@code 192.168.2.1}
     * @return the address
     * @throws DynamixException if the text is not an IPv4 address
     */
    public static Ipv4Address parse(String text) {
        if (!FORMAT.matcher(text).matches()) {
            throw new DynamixException("'" + text + "' is not an IPv4 address");
        }
        int bits = 0;
        for (String part : text.split("\\.")) {
            bits = bits << Byte.SIZE | Integer.parseInt(part);
        }
        return new Ipv4Address(bits);
    }

    /**
     * Returns the address found the given number of addresses further.
     *
     * @param offset number of addresses to move forward
     * @return the address reached
     */
    public Ipv4Address plus(int offset) {
        return new Ipv4Address(bits + offset);
    }

    @Override
    public String toString() {
        return "%d.%d.%d.%d".formatted(
                bits >>> 3 * Byte.SIZE,
                bits >>> 2 * Byte.SIZE & BYTE_MASK,
                bits >>> Byte.SIZE & BYTE_MASK,
                bits & BYTE_MASK);
    }
}
