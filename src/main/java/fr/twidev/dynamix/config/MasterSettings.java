package fr.twidev.dynamix.config;

import fr.twidev.dynamix.network.Ipv4Address;

/**
 * Addresses of the master, the machine Dynamix runs on.
 *
 * @param publicIp  public address the nodes open their tunnel to
 * @param tunnelIp  local address the master sends its tunnel traffic from
 * @param serviceIp internal address of the shared services (Redis, SQL, CloudNet)
 */
public record MasterSettings(Ipv4Address publicIp, Ipv4Address tunnelIp, Ipv4Address serviceIp) {
}
