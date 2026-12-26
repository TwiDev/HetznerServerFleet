package fr.twidev.dynamix.config;

import fr.twidev.dynamix.provisioning.ServerImage;

/**
 * Where and from which image the servers are created.
 *
 * @param location name of the data center, such as {@code nbg1}
 * @param image    system of the servers
 */
public record HetznerSettings(String location, ServerImage image) {
}
