package fr.twidev.dynamix.cloud;

import fr.twidev.dynamix.common.Secret;

import java.util.Map;

/**
 * Description of a server to create.
 *
 * @param name        name of the server, which has to be a valid host name
 * @param machineType name of the server type
 * @param location    name of the data center
 * @param image       name of the system to install
 * @param sshKeyId    id of the SSH key giving access to the server
 * @param volumeId    id of the volume to attach
 * @param userData    cloud-init document run on the first boot, secret as it contains passwords
 * @param labels      labels to put on the server, by key
 */
public record CloudServerSpec(
        String name,
        String machineType,
        String location,
        String image,
        long sshKeyId,
        long volumeId,
        Secret userData,
        Map<String, String> labels) {

    /**
     * Copies the labels, so that the description never changes.
     *
     * @param name        name of the server, which has to be a valid host name
     * @param machineType name of the server type
     * @param location    name of the data center
     * @param image       name of the system to install
     * @param sshKeyId    id of the SSH key giving access to the server
     * @param volumeId    id of the volume to attach
     * @param userData    cloud-init document run on the first boot, secret as it contains passwords
     * @param labels      labels to put on the server, by key
     */
    public CloudServerSpec {
        labels = Map.copyOf(labels);
    }
}
