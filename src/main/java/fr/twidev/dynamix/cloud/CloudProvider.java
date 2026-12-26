package fr.twidev.dynamix.cloud;

import java.util.List;
import java.util.Optional;

/**
 * The operations Dynamix needs from a cloud provider.
 *
 * <p>Every method throws {@link CloudProviderException} when the provider rejects the request or
 * cannot be reached.
 */
public interface CloudProvider {

    /**
     * Lists every server carrying the given label.
     *
     * @param label key of the label, whatever its value
     * @return the servers, in no particular order
     */
    List<CloudServer> listServers(String label);

    /**
     * Creates and starts a server.
     *
     * @param spec description of the server
     * @return the server, which may still be booting
     */
    CloudServer createServer(CloudServerSpec spec);

    /**
     * Deletes a server and waits until it is gone.
     *
     * @param serverId id of the server
     */
    void deleteServer(long serverId);

    /**
     * Detaches a volume from the server using it, if any, and waits until it is free.
     *
     * @param volumeId id of the volume
     */
    void detachVolume(long volumeId);

    /**
     * Lists the sizes a server can have.
     *
     * @return the server types
     */
    List<MachineType> listMachineTypes();

    /**
     * Finds a server type by its name.
     *
     * @param name name such as {@code cpx31}
     * @return the server type, or nothing if the provider does not have it
     */
    Optional<MachineType> findMachineType(String name);

    /**
     * Finds the id of an SSH key by its name.
     *
     * @param name name given to the key at the provider
     * @return the id, or nothing if there is no such key
     */
    Optional<Long> findSshKeyId(String name);
}
