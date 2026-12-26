package fr.twidev.dynamix.network;

/**
 * One end of a GRE tunnel. The master and the node each have their own, describing the same link from
 * opposite sides.
 *
 * @param device  name of the network interface
 * @param local   address the tunnel leaves from
 * @param remote  public address of the other end
 * @param address address of this end inside the tunnel
 * @param subnet  subnet shared by both ends
 */
public record GreTunnel(
        String device, Ipv4Address local, Ipv4Address remote, Ipv4Address address, Ipv4Subnet subnet) {

    /**
     * Address of this end with the size of the subnet, such as {@code 192.168.2.1/30}.
     *
     * @return the address in CIDR notation
     */
    public String interfaceAddress() {
        return address + "/" + subnet.prefixLength();
    }
}
