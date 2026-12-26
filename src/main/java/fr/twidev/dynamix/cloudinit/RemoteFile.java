package fr.twidev.dynamix.cloudinit;

import fr.twidev.dynamix.common.RemotePath;

/**
 * A file to create on a server.
 *
 * @param path    path of the file
 * @param content content of the file, which may be secret
 * @param owner   user and group owning the file
 * @param mode    who can read the file
 */
public record RemoteFile(RemotePath path, String content, String owner, FileMode mode) {

    private static final String ROOT = "root";

    /**
     * A file of the system, without anything secret in it.
     *
     * @param path    final path of the file
     * @param content content of the file
     * @return the file, owned by root
     */
    public static RemoteFile readable(RemotePath path, String content) {
        return new RemoteFile(path, content, ROOT, FileMode.PUBLIC);
    }

    /**
     * A file that only one user can read.
     *
     * @param path    final path of the file
     * @param content content of the file
     * @param owner   only user able to read it
     * @return the file
     */
    public static RemoteFile secret(RemotePath path, String content, String owner) {
        return new RemoteFile(path, content, owner, FileMode.PRIVATE);
    }

    /**
     * A file waiting for its turn, hidden from everyone but root whatever it becomes.
     *
     * @param path    temporary path of the file
     * @param content content of the file
     * @return the file, owned by root
     */
    static RemoteFile staged(RemotePath path, String content) {
        return secret(path, content, ROOT);
    }

    /** Leaves the content out, as it may be secret. */
    @Override
    public String toString() {
        return "RemoteFile[path=%s, owner=%s, mode=%s]".formatted(path, owner, mode);
    }
}
