package fr.twidev.dynamix.common;

/**
 * An amount of memory.
 *
 * @param megabytes number of megabytes
 */
public record MemorySize(long megabytes) implements Comparable<MemorySize> {

    private static final long MEGABYTES_PER_GIGABYTE = 1000;

    /**
     * Creates a size from a number of megabytes.
     *
     * @param megabytes number of megabytes
     * @return the size
     */
    public static MemorySize ofMegabytes(long megabytes) {
        return new MemorySize(megabytes);
    }

    /**
     * Creates a size from a number of gigabytes, of 1000 megabytes each.
     *
     * @param gigabytes number of gigabytes
     * @return the size
     */
    public static MemorySize ofGigabytes(long gigabytes) {
        return new MemorySize(gigabytes * MEGABYTES_PER_GIGABYTE);
    }

    /**
     * Subtracts another size. The result is negative if the other size is larger.
     *
     * @param other size to take away
     * @return what is left
     */
    public MemorySize minus(MemorySize other) {
        return new MemorySize(megabytes - other.megabytes);
    }

    @Override
    public int compareTo(MemorySize other) {
        return Long.compare(megabytes, other.megabytes);
    }

    @Override
    public String toString() {
        return megabytes % MEGABYTES_PER_GIGABYTE == 0
                ? megabytes / MEGABYTES_PER_GIGABYTE + " GB"
                : megabytes + " MB";
    }
}
