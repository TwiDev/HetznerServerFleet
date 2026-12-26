package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.RemotePath;

import java.time.Duration;

/** Files, directories and other basics. */
public final class Coreutils {

    private Coreutils() {
    }

    /**
     * Copies a file and sets its owner and its mode at once, so that it is never readable by others.
     *
     * @param source file to copy
     * @param target path of the copy, whose directories are created if needed
     * @param owner  user and group owning the copy
     * @param mode   permissions of the copy, in octal
     * @return the command
     */
    public static Command install(RemotePath source, RemotePath target, String owner, String mode) {
        return Command.of("install", "-D", "--owner=" + owner, "--group=" + owner, "--mode=" + mode, source, target);
    }

    /**
     * Creates a directory and its parents, unless they exist already.
     *
     * @param directory path of the directory
     * @return the command
     */
    public static Command createDirectory(RemotePath directory) {
        return Command.of("mkdir", "--parents", directory);
    }

    /**
     * Copies a directory, with its name, into another one.
     *
     * @param source directory to copy
     * @param parent existing directory that receives the copy
     * @return the command
     */
    public static Command copyDirectory(RemotePath source, RemotePath parent) {
        return Command.of("cp", "--recursive", "--target-directory=" + parent, source);
    }

    /**
     * Deletes a directory and everything in it.
     *
     * @param directory path of the directory
     * @return the command
     */
    public static Command deleteDirectory(RemotePath directory) {
        return Command.of("rm", "--recursive", directory);
    }

    /**
     * Waits before the next command.
     *
     * @param duration time to wait, rounded down to the second
     * @return the command
     */
    public static Command sleep(Duration duration) {
        return Command.of("sleep", duration.toSeconds());
    }
}
