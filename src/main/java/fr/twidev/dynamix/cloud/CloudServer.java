package fr.twidev.dynamix.cloud;

import fr.twidev.dynamix.network.Ipv4Address;

import java.util.Map;
import java.util.Optional;

/**
 * A server as seen by the cloud provider.
 *
 * @param id       id given by the provider
 * @param name     name of the server
 * @param publicIp public address, if the server has one
 * @param labels   labels of the server, by key
 */
public record CloudServer(long id, String name, Optional<Ipv4Address> publicIp, Map<String, String> labels) {

    /**
     * Copies the labels, so that the server never changes.
     *
     * @param id       id given by the provider
     * @param name     name of the server
     * @param publicIp public address, if the server has one
     * @param labels   labels of the server, by key
     */
    public CloudServer {
        labels = Map.copyOf(labels);
    }
}
