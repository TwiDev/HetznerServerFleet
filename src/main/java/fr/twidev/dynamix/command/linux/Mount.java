package fr.twidev.dynamix.command.linux;

import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.common.RemotePath;

/** File systems, with {@code mount}. */
public final class Mount {

    private Mount() {
    }

    /**
     * Gives access to the files of a device, without being able to change them.
     *
     * @param device    path of the device
     * @param directory existing directory the files appear in
     * @return the command
     */
    public static Command readOnly(RemotePath device, RemotePath directory) {
        return Command.of("mount", "--options", "ro", device, directory);
    }

    /**
     * Stops giving access to the files of a device.
     *
     * @param directory directory the files appear in
     * @return the command
     */
    public static Command unmount(RemotePath directory) {
        return Command.of("umount", directory);
    }
}
