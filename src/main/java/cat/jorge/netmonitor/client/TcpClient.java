/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cat.jorge.netmonitor.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 *
 * @author Usuario
 */
public class TcpClient {
    public static void main(String[] args) {
        try (Socket socket = new Socket("127.0.0.1", 5000);
             DatagramSocket socketUdp = new DatagramSocket();
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true,
                     StandardCharsets.UTF_8);
             Scanner teclat = new Scanner(System.in)) {

            out.println("UDPPORT " + socketUdp.getLocalPort());
            new Thread(new UdpNotificationListener(socketUdp)).start();

            boolean sortir = false;
            while (!sortir) {
                System.out.println("\n1. TIME  2. ECHO  3. COUNT  4. BYE  5. SHUTDOWN");
                System.out.print("Opció: ");
                if (!teclat.hasNextLine()) {
                    break;
                }
                String opcio = teclat.nextLine().trim();
                if (socketUdp.isClosed()) { // el servidor s'ha apagat
                    break;
                }

                String comanda;
                switch (opcio) {
                    case "1":
                        comanda = "TIME";
                        break;
                    case "2":
                        System.out.print("Missatge: ");
                        comanda = "ECHO " + teclat.nextLine();
                        break;
                    case "3":
                        comanda = "COUNT";
                        break;
                    case "4":
                        comanda = "BYE";
                        break;
                    case "5":
                        comanda = "SHUTDOWN";
                        break;
                    default:
                        System.out.println("Opció no vàlida");
                        continue;
                }

                out.println(comanda);
                String resposta = in.readLine();
                if (resposta == null) {
                    System.out.println("El servidor ha tancat la connexió");
                    break;
                }
                System.out.println("Resposta: " + resposta);
                sortir = comanda.equals("BYE")
                        || (comanda.equals("SHUTDOWN") && resposta.equals("OK"));
            }
        } catch (IOException e) {
            System.err.println("Error de connexió: " + e.getMessage());
        }
    }
}