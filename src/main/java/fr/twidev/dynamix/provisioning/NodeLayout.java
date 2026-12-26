package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.common.RemotePath;

/**
 * Where things are on a node.
 */
final class NodeLayout {

    /** Interface of the tunnel to the master. */
    static final String TUNNEL_DEVICE = "gre1";

    /** Home of root, which CloudNet runs as. */
    static final RemotePath ROOT_HOME = RemotePath.of("/root");
    /** Directory of the user homes. */
    static final RemotePath HOMES = RemotePath.of("/home");

    /** Directory of CloudNet, on the volume and on the node. */
    static final String CLOUDNET_DIRECTORY = "dyna";
    /** Directory of the internal services, on the volume and on the node. */
    static final String SERVICES_DIRECTORY = "snk";
    /** Directory of the settings of the services, on the volume and on the node. */
    static final String SETTINGS_DIRECTORY = "data";

    /** Where CloudNet is once copied. */
    static final RemotePath CLOUDNET = ROOT_HOME.resolve(CLOUDNET_DIRECTORY);
    /** Where the settings of the services are once copied. */
    static final RemotePath SETTINGS = HOMES.resolve(SETTINGS_DIRECTORY);

    private NodeLayout() {
    }
}
