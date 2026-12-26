/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.jorge.netmonitor.server;

import java.net.InetAddress;

/**
 *
 * @author Usuario
 */
public class ClientInfo {
    private final InetAddress address;
    private final int udpPort;

    public ClientInfo(InetAddress address, int udpPort) {
        this.address = address;
        this.udpPort = udpPort;
    }

    public InetAddress getAddress() {
        return address;
    }

    public int getUdpPort() {
        return udpPort;
    }
}
