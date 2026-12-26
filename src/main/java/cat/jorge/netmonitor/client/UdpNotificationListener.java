/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.jorge.netmonitor.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author Usuario
 */
public class UdpNotificationListener implements Runnable {
    private final DatagramSocket socketUdp;

    public UdpNotificationListener(DatagramSocket socketUdp) {
        this.socketUdp = socketUdp;
    }

    @Override
    public void run() {
        byte[] buffer = new byte[4096];

        while (!socketUdp.isClosed()) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socketUdp.receive(packet);
                String text = new String(packet.getData(), 0, packet.getLength(),
                        StandardCharsets.UTF_8);
                System.out.println("\n[ALERTA UDP] " + text);

                if (text.startsWith("SERVER_DOWN|")) {
                    System.out.println("Prem Intro per sortir");
                    socketUdp.close();
                }
            } catch (IOException e) { 
                if (!socketUdp.isClosed()) {
                    System.err.println("Error UDP: " + e.getMessage());
                }
            }
        }
    }
}
