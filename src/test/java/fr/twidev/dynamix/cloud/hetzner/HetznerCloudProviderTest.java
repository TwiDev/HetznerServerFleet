package fr.twidev.dynamix.cloud.hetzner;

import fr.twidev.dynamix.cloud.CloudProviderException;
import fr.twidev.dynamix.cloud.CloudServer;
import me.tomsdevsn.hetznercloud.HetznerCloudAPI;
import me.tomsdevsn.hetznercloud.objects.general.Action;
import me.tomsdevsn.hetznercloud.objects.general.Meta;
import me.tomsdevsn.hetznercloud.objects.general.Server;
import me.tomsdevsn.hetznercloud.objects.general.Volume;
import me.tomsdevsn.hetznercloud.objects.pagination.PaginationParameters;
import me.tomsdevsn.hetznercloud.objects.response.ActionResponse;
import me.tomsdevsn.hetznercloud.objects.response.ServersResponse;
import me.tomsdevsn.hetznercloud.objects.response.VolumeResponse;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HetznerCloudProviderTest {

    private final StubApi api = new StubApi();
    private final HetznerCloudProvider provider = new HetznerCloudProvider(api, Duration.ZERO);

    @Test
    void readsEveryPage() {
        List<CloudServer> servers = provider.listServers("dynamix");

        assertEquals(List.of(1L, 2L, 3L), servers.stream().map(CloudServer::id).toList());
    }

    @Test
    void waitsUntilTheVolumeIsFree() {
        api.volume.setServer(12L);
        api.statuses.addAll(List.of("running", "running", "success"));

        provider.detachVolume(42);

        assertTrue(api.detached);
        assertTrue(api.statuses.isEmpty(), "the action must be followed to its end");
    }

    @Test
    void leavesAFreeVolumeAlone() {
        provider.detachVolume(42);

        assertFalse(api.detached);
    }

    @Test
    void reportsAFailedAction() {
        api.volume.setServer(12L);
        api.statuses.addAll(List.of("running", "error"));

        assertThrows(CloudProviderException.class, () -> provider.detachVolume(42));
    }

    @Test
    void wrapsClientErrors() {
        api.broken = true;

        CloudProviderException e =
                assertThrows(CloudProviderException.class, () -> provider.listServers("dynamix"));
        assertTrue(e.getMessage().contains("timeout"));
    }

    /** Overrides the calls used by the provider, so that nothing leaves the machine. */
    private static final class StubApi extends HetznerCloudAPI {

        private final Volume volume = new Volume();
        private final Deque<String> statuses = new ArrayDeque<>();
        private boolean detached;
        private boolean broken;

        private StubApi() {
            super("test-token");
        }

        @Override
        public ServersResponse getServers(String labelSelector, PaginationParameters parameters) {
            if (broken) {
                throw new IllegalStateException("timeout");
            }
            Meta.Pagination pagination = new Meta.Pagination();
            pagination.setNextPage(parameters.page == 1 ? 2L : null);
            Meta meta = new Meta();
            meta.setPagination(pagination);

            ServersResponse response = new ServersResponse();
            response.setServers(parameters.page == 1 ? List.of(server(1), server(2)) : List.of(server(3)));
            response.setMeta(meta);
            return response;
        }

        @Override
        public VolumeResponse getVolume(long id) {
            VolumeResponse response = new VolumeResponse();
            response.setVolume(volume);
            return response;
        }

        @Override
        public ActionResponse detachVolume(long id) {
            detached = true;
            return nextAction();
        }

        @Override
        public ActionResponse getAction(long id) {
            return nextAction();
        }

        private ActionResponse nextAction() {
            Action action = new Action();
            action.setId(7L);
            action.setCommand("detach_volume");
            action.setStatus(statuses.remove());
            ActionResponse response = new ActionResponse();
            response.setAction(action);
            return response;
        }

        private static Server server(long id) {
            Server server = new Server();
            server.setId(id);
            server.setName("server-" + id);
            return server;
        }
    }
}
