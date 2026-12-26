package cat.jorge.netmonitor.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Usuario
 */
public class TcpServer {
    public static void main(String[] args) {
        final int PORT = 5000;

        ExecutorService pool = Executors.newCachedThreadPool();
        ClientRegistry registry = new ClientRegistry();
        Set<Socket> sessions = ConcurrentHashMap.newKeySet();
        UdpBroadcaster broadcaster = null;

        try (ServerSocket servidor = new ServerSocket(PORT)) {
            broadcaster = new UdpBroadcaster(registry);
            System.out.println("Servidor TCP concurrent escoltant al port " + PORT);

            while (!servidor.isClosed()) {
                try {
                    Socket clientSocket = servidor.accept();
                    sessions.add(clientSocket);
                    pool.execute(new ClientHandler(clientSocket, registry, broadcaster,
                            servidor, sessions));
                } catch (IOException e) {
                    if (!servidor.isClosed()) {
                        throw e;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error crític al servidor: " + e.getMessage());
        } finally {
            // Tanca les sessions obertes perquè els fils puguin acabar
            for (Socket s : sessions) {
                try {
                    s.close();
                } catch (IOException e) {
                    System.err.println("Error en tancar una sessió: " + e.getMessage());
                }
            }
            pool.shutdown();
            try {
                pool.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (broadcaster != null) {
                broadcaster.tancar();
            }
            System.out.println("Servidor aturat");
        }
    }
}
