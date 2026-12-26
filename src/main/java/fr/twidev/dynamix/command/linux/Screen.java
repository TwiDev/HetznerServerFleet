package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.RemotePath;

/** Detached consoles, with {@code screen}. */
public final class Screen {

    /** Package of the distribution that provides it. */
    public static final String PACKAGE = "screen";

    private static final String PROGRAM = "screen";
    private static final String ENTER = "\n";

    private Screen() {
    }

    /**
     * Starts a program in a new session.
     *
     * @param session   name of the session
     * @param directory directory the program runs in
     * @param program   program to start
     * @return the command, which returns at once
     */
    public static Command start(String session, RemotePath directory, Command program) {
        return Command.of("env", "--chdir=" + directory, PROGRAM, "-d", "-m", "-S", session).running(program);
    }

    /**
     * Types a line in the console of a session.
     *
     * @param session name of the session
     * @param line    text to type, followed by the Enter key
     * @return the command, which fails if there is no such session
     */
    public static Command type(String session, String line) {
        return Command.of(PROGRAM, "-S", session, "-X", "stuff", line + ENTER);
    }
}
