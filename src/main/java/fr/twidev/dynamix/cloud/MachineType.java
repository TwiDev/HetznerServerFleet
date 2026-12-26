package fr.twidev.dynamix.cloud;

import fr.twidev.dynamix.common.MemorySize;

/**
 * A server size offered by the cloud provider.
 *
 * @param name    name such as {@code cpx31}
 * @param cpuType whether the processor is shared with other customers or dedicated
 * @param cores   number of cores
 * @param memory  memory of the server
 * @param disk    size of the local disk
 */
public record MachineType(String name, String cpuType, long cores, MemorySize memory, MemorySize disk) {
}
