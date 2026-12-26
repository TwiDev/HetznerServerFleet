package fr.twidev.dynamix.common;

/**
 * Absolute path on a Linux machine, whatever the system Dynamix itself runs on.
 *
 * @param value text of the path, starting with a slash and not ending with one
 */
public record RemotePath(String value) {

    private static final String SEPARATOR = "/";

    /**
     * Checks that the path is absolute and does not end with a slash.
     *
     * @param value text of the path, starting with a slash and not ending with one
     * @throws IllegalArgumentException if it is relative, or ends with a slash
     */
    public RemotePath {
        if (!value.startsWith(SEPARATOR) || value.endsWith(SEPARATOR)) {
            throw new IllegalArgumentException("Not an absolute path: " + value);
        }
    }

    /**
     * Creates a path from its text form.
     *
     * @param value absolute path, without a final slash
     * @return the path
     * @throws IllegalArgumentException if the path is relative, or ends with a slash
     */
    public static RemotePath of(String value) {
        return new RemotePath(value);
    }

    /**
     * Returns the path of something inside this directory.
     *
     * @param child relative path, which can have several levels
     * @return the full path of the child
     */
    public RemotePath resolve(String child) {
        return new RemotePath(value + SEPARATOR + child);
    }

    /**
     * Returns the last part of the path.
     *
     * @return the name of the file or of the directory
     */
    public String fileName() {
        return value.substring(value.lastIndexOf(SEPARATOR) + 1);
    }

    @Override
    public String toString() {
        return value;
    }
}
