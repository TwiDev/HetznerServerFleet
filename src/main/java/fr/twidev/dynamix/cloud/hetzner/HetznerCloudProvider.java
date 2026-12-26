package fr.twidev.dynamix.cloud.hetzner;

import fr.twidev.dynamix.cloud.CloudProvider;
import fr.twidev.dynamix.cloud.CloudProviderException;
import fr.twidev.dynamix.cloud.CloudServer;
import fr.twidev.dynamix.cloud.CloudServerSpec;
import fr.twidev.dynamix.cloud.MachineType;
import fr.twidev.dynamix.common.MemorySize;
import fr.twidev.dynamix.network.Ipv4Address;
import me.tomsdevsn.hetznercloud.HetznerCloudAPI;
import me.tomsdevsn.hetznercloud.objects.general.Action;
import me.tomsdevsn.hetznercloud.objects.general.Meta;
import me.tomsdevsn.hetznercloud.objects.general.PublicNet;
import me.tomsdevsn.hetznercloud.objects.general.SSHKey;
import me.tomsdevsn.hetznercloud.objects.general.Server;
import me.tomsdevsn.hetznercloud.objects.general.ServerType;
import me.tomsdevsn.hetznercloud.objects.general.Volume;
import me.tomsdevsn.hetznercloud.objects.pagination.PaginationParameters;
import me.tomsdevsn.hetznercloud.objects.request.CreateServerRequest;
import me.tomsdevsn.hetznercloud.objects.response.ServersResponse;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * {@link CloudProvider} for Hetzner Cloud.
 */
public final class HetznerCloudProvider implements CloudProvider {

    private static final int PAGE_SIZE = 50;
    private static final Duration DEFAULT_POLL_INTERVAL = Duration.ofSeconds(1);
    private static final int MAX_POLLS = 120;
    private static final String ACTION_RUNNING = "running";
    private static final String ACTION_SUCCESS = "success";
    /** Limit set by Hetzner. */
    private static final int MAX_USER_DATA_BYTES = 32 * 1024;

    private final HetznerCloudAPI api;
    private final Duration pollInterval;

    /**
     * Creates a provider that checks running actions every second.
     *
     * @param api client of the Hetzner API, with its token
     */
    public HetznerCloudProvider(HetznerCloudAPI api) {
        this(api, DEFAULT_POLL_INTERVAL);
    }

    /**
     * Creates a provider with a chosen interval, so that tests do not wait.
     *
     * @param api          client of the Hetzner API
     * @param pollInterval time between two checks of a running action
     */
    HetznerCloudProvider(HetznerCloudAPI api, Duration pollInterval) {
        this.api = api;
        this.pollInterval = pollInterval;
    }

    @Override
    public List<CloudServer> listServers(String label) {
        List<CloudServer> servers = new ArrayList<>();
        Integer page = 1;
        while (page != null) {
            PaginationParameters parameters = new PaginationParameters(page, PAGE_SIZE);
            ServersResponse response = call("list the servers", () -> api.getServers(label, parameters));
            response.getServers().stream().map(HetznerCloudProvider::toCloudServer).forEach(servers::add);
            page = nextPage(response.getMeta());
        }
        return servers;
    }

    @Override
    public CloudServer createServer(CloudServerSpec spec) {
        String userData = spec.userData().reveal();
        if (userData.getBytes(StandardCharsets.UTF_8).length > MAX_USER_DATA_BYTES) {
            throw new CloudProviderException("The cloud-init script exceeds " + MAX_USER_DATA_BYTES + " bytes");
        }
        CreateServerRequest request = CreateServerRequest.builder()
                .name(spec.name())
                .serverType(spec.machineType())
                .location(spec.location())
                .image(spec.image())
                .sshKey(spec.sshKeyId())
                .volume(spec.volumeId())
                .userData(userData)
                .labels(spec.labels())
                .startAfterCreate(true)
                .build();
        return toCloudServer(call("create the server", () -> api.createServer(request)).getServer());
    }

    @Override
    public void deleteServer(long serverId) {
        waitFor(call("delete the server", () -> api.deleteServer(serverId)).getAction());
    }

    @Override
    public void detachVolume(long volumeId) {
        Volume volume = call("read volume " + volumeId, () -> api.getVolume(volumeId)).getVolume();
        if (volume.getServer() != null) {
            waitFor(call("detach volume " + volumeId, () -> api.detachVolume(volumeId)).getAction());
        }
    }

    @Override
    public List<MachineType> listMachineTypes() {
        return call("list the server types", () -> api.getServerTypes(new PaginationParameters(1, PAGE_SIZE)))
                .getServerTypes().stream().map(HetznerCloudProvider::toMachineType).toList();
    }

    @Override
    public Optional<MachineType> findMachineType(String name) {
        return call("read server type " + name, () -> api.getServerTypeByName(name))
                .getServerTypes().stream().map(HetznerCloudProvider::toMachineType).findFirst();
    }

    @Override
    public Optional<Long> findSshKeyId(String name) {
        return call("read SSH key " + name, () -> api.getSSHKey(name))
                .getSshKeys().stream().map(SSHKey::getId).findFirst();
    }

    /**
     * Waits for an action to finish. Hetzner only acknowledges requests: until the action is over the
     * resource stays locked, and using it is refused.
     */
    private void waitFor(Action action) {
        Action current = action;
        for (int polls = 0; ACTION_RUNNING.equals(current.getStatus()); polls++) {
            if (polls == MAX_POLLS) {
                throw new CloudProviderException("Hetzner action '" + action.getCommand() + "' takes too long");
            }
            pause();
            current = call("read action " + action.getId(), () -> api.getAction(action.getId())).getAction();
        }
        if (!ACTION_SUCCESS.equals(current.getStatus())) {
            String reason = current.getError() == null ? current.getStatus() : current.getError().getMessage();
            throw new CloudProviderException("Hetzner action '" + action.getCommand() + "' failed: " + reason);
        }
    }

    private void pause() {
        try {
            Thread.sleep(pollInterval.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CloudProviderException("Interrupted while waiting for Hetzner", e);
        }
    }

    /** The client reports API and network errors as plain runtime exceptions: give them a context. */
    private static <T> T call(String description, Supplier<T> request) {
        try {
            return request.get();
        } catch (RuntimeException e) {
            throw new CloudProviderException("Cannot " + description + ": " + e.getMessage(), e);
        }
    }

    private static Integer nextPage(Meta meta) {
        if (meta == null || meta.getPagination() == null || meta.getPagination().getNextPage() == null) {
            return null;
        }
        return meta.getPagination().getNextPage().intValue();
    }

    private static CloudServer toCloudServer(Server server) {
        Optional<Ipv4Address> publicIp = Optional.ofNullable(server.getPublicNet())
                .map(PublicNet::getIpv4)
                .map(PublicNet.IPv4::getIp)
                .map(Ipv4Address::parse);
        Map<String, String> labels = server.getLabels() == null ? Map.of() : server.getLabels();
        return new CloudServer(server.getId(), server.getName(), publicIp, labels);
    }

    private static MachineType toMachineType(ServerType type) {
        return new MachineType(
                type.getName(),
                type.getCpuType(),
                type.getCores(),
                MemorySize.ofGigabytes(type.getMemory()),
                MemorySize.ofGigabytes(type.getDisk()));
    }
}
