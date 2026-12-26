package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.cloudinit.CloudInit;
import fr.twidev.dynamix.cloudinit.RemoteFile;
import fr.twidev.dynamix.command.linux.Ip;
import fr.twidev.dynamix.command.linux.Sysctl;
import fr.twidev.dynamix.common.RemotePath;
import fr.twidev.dynamix.network.GreTunnel;
import fr.twidev.dynamix.network.Ipv4Address;

/** Opens the node side of the tunnel to the master. */
public final class TunnelStep implements ProvisioningStep {

    private static final RemoteFile FORWARDING = RemoteFile.readable(
            RemotePath.of("/etc/sysctl.d/99-dynamix.conf"), "net.ipv4.ip_forward = 1\n");

    /** Creates the step. It has no state, and can be shared by several templates. */
    public TunnelStep() {
    }

    @Override
    public String title() {
        return "Tunnel to the master";
    }

    @Override
    public void apply(ProvisioningContext context, CloudInit.Builder script) {
        script.install(FORWARDING)
                .run(Sysctl.load(FORWARDING.path()))
                .run(Ip.openTunnel(new GreTunnel(
                        NodeLayout.TUNNEL_DEVICE,
                        Ipv4Address.ANY,
                        context.masterPublicIp(),
                        context.link().node(),
                        context.link().subnet())));
    }
}
