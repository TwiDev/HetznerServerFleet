package fr.twidev.dynamix.network;

import fr.twidev.dynamix.common.DynamixException;

/**
 * A range of IPv4 addresses, such as {@code 192.168.0.0/16}.
 *
 * @param address      first address of the range
 * @param prefixLength number of leading bits shared by every address of the range
 */
public record Ipv4Subnet(Ipv4Address address, int prefixLength) {

    /** Every IPv4 address. */
    public static final Ipv4Subnet EVERYWHERE = new Ipv4Subnet(Ipv4Address.ANY, 0);

    private static final String SEPARATOR = "/";

    /**
     * Checks that the address is the first one of a range of this size.
     *
     * @param address      first address of the range
     * @param prefixLength number of leading bits shared by every address of the range
     * @throws DynamixException if the prefix length is not between 0 and 32, or if the address is inside the
     *         range instead of at its start
     */
    public Ipv4Subnet {
        if (prefixLength < 0 || prefixLength > Integer.SIZE) {
            throw new DynamixException("A prefix length is between 0 and " + Integer.SIZE);
        }
        if ((address.bits() & mask(prefixLength)) != address.bits()) {
            throw new DynamixException(address + " is not the first address of a /" + prefixLength);
        }
    }

    /**
     * Reads a range in CIDR notation.
     *
     * @param text range such as {@code 192.168.0.0/16}
     * @return the range
     * @throws DynamixException if the text is not a range, or does not start at its first address
     */
    public static Ipv4Subnet parse(String text) {
        String[] parts = text.split(SEPARATOR, -1);
        if (parts.length != 2 || !parts[1].matches("\\d{1,2}")) {
            throw new DynamixException("'" + text + "' is not a range of addresses, such as 192.168.0.0/16");
        }
        return new Ipv4Subnet(Ipv4Address.parse(parts[0]), Integer.parseInt(parts[1]));
    }

    /**
     * Tells whether an address belongs to the range.
     *
     * @param candidate address to look for
     * @return whether the address is in the range
     */
    public boolean contains(Ipv4Address candidate) {
        return (candidate.bits() & mask(prefixLength)) == address.bits();
    }

    /**
     * Returns the smaller range found at the given position.
     *
     * @param index           position, starting at 0
     * @param newPrefixLength size of the smaller ranges
     * @return the smaller range
     */
    public Ipv4Subnet divide(int index, int newPrefixLength) {
        return new Ipv4Subnet(address.plus(index << Integer.SIZE - newPrefixLength), newPrefixLength);
    }

    /**
     * Returns the nth address of the range, 0 being the network itself.
     *
     * @param number position of the address in the range
     * @return the address
     */
    public Ipv4Address host(int number) {
        return address.plus(number);
    }

    @Override
    public String toString() {
        return address + SEPARATOR + prefixLength;
    }

    private static int mask(int prefixLength) {
        // Java ignores a shift by 32 bits, hence the special case.
        return prefixLength == 0 ? 0 : -1 << Integer.SIZE - prefixLength;
    }
}
