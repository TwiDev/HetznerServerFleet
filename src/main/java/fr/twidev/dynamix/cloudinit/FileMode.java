package fr.twidev.dynamix.cloudinit;

/**
 * Who can read a file. Only its owner can ever change it.
 */
public enum FileMode {

    /** Readable by everyone. */
    PUBLIC("0644"),
    /** Readable by its owner only. */
    PRIVATE("0600");

    private final String octal;

    FileMode(String octal) {
        this.octal = octal;
    }

    /**
     * Returns the permissions in the form Linux commands expect.
     *
     * @return four octal digits
     */
    public String octal() {
        return octal;
    }
}
