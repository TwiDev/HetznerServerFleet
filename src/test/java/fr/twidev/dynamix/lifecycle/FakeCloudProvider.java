package fr.twidev.dynamix.lifecycle;

import fr.twidev.dynamix.cloud.CloudProvider;
import fr.twidev.dynamix.cloud.CloudProviderException;
import fr.twidev.dynamix.cloud.CloudServer;
import fr.twidev.dynamix.cloud.CloudServerSpec;
import fr.twidev.dynamix.cloud.MachineType;
import fr.twidev.dynamix.common.MemorySize;
import fr.twidev.dynamix.network.Ipv4Address;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Cloud provider that keeps its servers in memory. */
public final class FakeCloudProvider implements CloudProvider {

    public final Map<Long, CloudServer> servers = new TreeMap<>();
    public final List<String> changes = new ArrayList<>();
    public CloudServerSpec lastSpec;
    boolean unreachable;
    boolean withoutIpv4;
    private long nextId = 1;

    @Override
    public List<CloudServer> listServers(String label) {
        if (unreachable) {
            throw new CloudProviderException("unreachable");
        }
        return servers.values().stream().filter(server -> server.labels().containsKey(label)).toList();
    }

    @Override
    public CloudServer createServer(CloudServerSpec spec) {
        long id = nextId++;
        changes.add("create");
        lastSpec = spec;
        Optional<Ipv4Address> ip =
                withoutIpv4 ? Optional.empty() : Optional.of(Ipv4Address.parse("198.51.100." + id));
        CloudServer server = new CloudServer(id, spec.name(), ip, spec.labels());
        servers.put(id, server);
        return server;
    }

    @Override
    public void deleteServer(long serverId) {
        changes.add("delete " + serverId);
        servers.remove(serverId);
    }

    @Override
    public void detachVolume(long volumeId) {
        changes.add("detach " + volumeId);
    }

    @Override
    public List<MachineType> listMachineTypes() {
        return List.of(
                new MachineType("cpx11", "shared", 2, MemorySize.ofGigabytes(2), MemorySize.ofGigabytes(40)),
                new MachineType("tiny", "shared", 1, MemorySize.ofGigabytes(1), MemorySize.ofGigabytes(10)));
    }

    @Override
    public Optional<MachineType> findMachineType(String name) {
        return listMachineTypes().stream().filter(type -> type.name().equals(name)).findFirst();
    }

    @Override
    public Optional<Long> findSshKeyId(String name) {
        return name.equals("admin") ? Optional.of(9L) : Optional.empty();
    }
}
