/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.jorge.netmonitor.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.Set;

/**
 *
 * @author Usuario
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ClientRegistry registry;
    private final UdpBroadcaster broadcaster;
    private final ServerSocket servidor;
    private final Set<Socket> sessions;

    public ClientHandler(Socket socket, ClientRegistry registry, UdpBroadcaster broadcaster,
            ServerSocket servidor, Set<Socket> sessions) {
        this.socket = socket;
        this.registry = registry;
        this.broadcaster = broadcaster;
        this.servidor = servidor;
        this.sessions = sessions;
    }

    @Override
    public void run() {
        ClientInfo info = null;
        String ip = socket.getInetAddress().getHostAddress();

        try (Socket s = socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true, StandardCharsets.UTF_8)) {

            info = registrar(in.readLine());
            if (info == null) {
                out.println("ERROR|Handshake incorrecte");
                return;
            }
            broadcaster.enviar("NEW_CLIENT|" + ip + " s'ha connectat");
            enviarTotal();

            String linia;
            while ((linia = in.readLine()) != null) {
                if (linia.equals("TIME")) {
                    out.println(LocalTime.now());
                } else if (linia.startsWith("ECHO ")) {
                    out.println("OK");
                    broadcaster.enviar("MSG|" + ip + ": " + linia.substring(5));
                } else if (linia.equals("COUNT")) {
                    out.println("CLIENTS|" + registry.getTotalClients());
                } else if (linia.equals("BYE")) {
                    out.println("BYE");
                    break;
                } else if (linia.equals("SHUTDOWN")) {
                    if (s.getInetAddress().isLoopbackAddress()) {
                        out.println("OK");
                        aturarServidor();
                        break;
                    }
                    out.println("ERROR|Permís denegat");
                } else {
                    out.println("ERROR|Comanda desconeguda");
                }
            }
        } catch (IOException e) {
            if (!servidor.isClosed()) { // en apagar el servidor és normal
                System.out.println("Connexió perduda amb " + ip + ": " + e.getMessage());
            }
        } finally {
            sessions.remove(socket);
            if (info != null) {
                registry.eliminarClient(info);
                broadcaster.enviar("CLIENT_LEFT|" + ip + " s'ha desconnectat");
                enviarTotal();
            }
        }
    }

    // Llegeix "UDPPORT <port>" i registra el client. Retorna null si no és vàlid.
    private ClientInfo registrar(String linia) {
        if (linia == null || !linia.startsWith("UDPPORT ")) {
            return null;
        }
        try {
            int port = Integer.parseInt(linia.substring(8).trim());
            if (port < 1 || port > 65535) {
                return null;
            }
            ClientInfo info = new ClientInfo(socket.getInetAddress(), port);
            registry.registrarClient(info);
            return info;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void enviarTotal() {
        broadcaster.enviar("TOTAL|Actualment hi ha " + registry.getTotalClients()
                + " clients connectats");
    }

    private void aturarServidor() {
        broadcaster.enviar("SERVER_DOWN|El servidor s'apaga");
        try {
            servidor.close(); // accept() deixa d'esperar
        } catch (IOException e) {
            System.err.println("Error en tancar el servidor: " + e.getMessage());
        }
    }
}
