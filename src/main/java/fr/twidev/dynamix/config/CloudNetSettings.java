package fr.twidev.dynamix.config;

import fr.twidev.dynamix.network.Port;

/**
 * How to reach the CloudNet master.
 *
 * @param screenSession name of the {@code screen} session its console runs in
 * @param nodePort      port the CloudNet nodes listen on
 */
public record CloudNetSettings(String screenSession, Port nodePort) {
}
