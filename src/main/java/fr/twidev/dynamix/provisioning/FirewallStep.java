package fr.twidev.dynamix.provisioning;

import fr.twidev.dynamix.cloudinit.CloudInit;
import fr.twidev.dynamix.command.linux.Ufw;
import fr.twidev.dynamix.command.linux.Ufw.Direction;
import fr.twidev.dynamix.command.linux.Ufw.Policy;
import fr.twidev.dynamix.network.Port;

/** Closes the server to the Internet, apart from SSH and the tunnel. */
public final class FirewallStep implements ProvisioningStep {

    /** Creates the step. It has no state, and can be shared by several templates. */
    public FirewallStep() {
    }

    @Override
    public String title() {
        return "Firewall";
    }

    @Override
    public void apply(ProvisioningContext context, CloudInit.Builder script) {
        script.packages(Ufw.PACKAGE)
                .run(Ufw.setDefault(Direction.OUTGOING, Policy.ALLOW))
                .run(Ufw.setDefault(Direction.INCOMING, Policy.DENY))
                .run(Ufw.allowPort(Port.SSH, context.sshSource()))
                .run(Ufw.allowTunnelFrom(context.masterPublicIp()))
                .run(Ufw.allowInterface(NodeLayout.TUNNEL_DEVICE, Direction.INCOMING))
                .run(Ufw.allowInterface(NodeLayout.TUNNEL_DEVICE, Direction.OUTGOING))
                .run(Ufw.enable());
    }
}
