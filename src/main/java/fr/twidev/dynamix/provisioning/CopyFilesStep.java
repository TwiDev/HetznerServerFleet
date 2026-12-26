package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.cloudinit.CloudInit;
import fr.twidev.dynamix.command.Command;
import fr.twidev.dynamix.command.linux.Coreutils;
import fr.twidev.dynamix.command.linux.Mount;
import fr.twidev.dynamix.common.RemotePath;

/** Copies the files of the node from the volume of the template. */
public final class CopyFilesStep implements ProvisioningStep {

    private static final RemotePath MOUNT_POINT = RemotePath.of("/mnt/dynamix");
    private static final RemotePath DEVICES = RemotePath.of("/dev/disk/by-id");
    /** Name Hetzner gives to the device of a volume, before its id. */
    private static final String DEVICE_PREFIX = "scsi-0HC_Volume_";

    /** Creates the step. It has no state, and can be shared by several templates. */
    public CopyFilesStep() {
    }

    @Override
    public String title() {
        return "Node files";
    }

    @Override
    public void apply(ProvisioningContext context, CloudInit.Builder script) {
        RemotePath device = DEVICES.resolve(DEVICE_PREFIX + context.template().volumeId());

        // Read-only: one node must not change what the next ones will receive.
        script.run(Coreutils.createDirectory(MOUNT_POINT))
                .run(Mount.readOnly(device, MOUNT_POINT))
                .run(copy(NodeLayout.CLOUDNET_DIRECTORY, NodeLayout.ROOT_HOME))
                .run(copy(NodeLayout.SERVICES_DIRECTORY, NodeLayout.ROOT_HOME))
                .run(copy(NodeLayout.SETTINGS_DIRECTORY, NodeLayout.HOMES))
                .run(Mount.unmount(MOUNT_POINT));
    }

    private static Command copy(String directory, RemotePath parent) {
        return Coreutils.copyDirectory(MOUNT_POINT.resolve(directory), parent);
    }
}
