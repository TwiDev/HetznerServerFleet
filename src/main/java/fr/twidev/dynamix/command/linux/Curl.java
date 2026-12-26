package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.RemotePath;

import java.net.URI;

/** Downloads, with {@code curl}. */
public final class Curl {

    /** Package of the distribution that provides it. */
    public static final String PACKAGE = "curl";
    /** Package of the certificates HTTPS relies on. */
    public static final String CERTIFICATES_PACKAGE = "ca-certificates";

    private Curl() {
    }

    /**
     * Downloads a file over HTTPS, and fails if the server does not answer with the file.
     *
     * @param source HTTPS address of the file
     * @param target path the file is saved at
     * @return the command
     */
    public static Command download(URI source, RemotePath target) {
        return Command.of("curl", "--fail", "--silent", "--show-error", "--location",
                "--proto", "=https", "--output", target, source);
    }
}
