/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.jorge.netmonitor.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;



/**
 *
 * @author Usuario
 */


public class UdpBroadcaster {
    private final DatagramSocket socket;
    private final ClientRegistry registry;

    public UdpBroadcaster(ClientRegistry registry) throws SocketException {
        this.registry = registry;
        this.socket = new DatagramSocket(6000);
    }

    public synchronized void enviar(String missatge) {
        byte[] dades = missatge.getBytes(StandardCharsets.UTF_8);

        for (ClientInfo client : registry.obtenirCopiaClients()) {
            try {
                DatagramPacket paquet = new DatagramPacket(
                        dades, dades.length,
                        client.getAddress(), client.getUdpPort());
                socket.send(paquet);
            } catch (IOException e) {
                System.err.println("No s'ha pogut enviar a "
                        + client.getAddress() + ": " + e.getMessage());
            }
        }
    }

    public void tancar() {
        socket.close();
    }
}