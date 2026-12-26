package cat.jorge.netmonitor.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Usuario
 */
public class TcpServer {
    public static void main(String[] args){
        final int PORT = 5000;
        
        ExecutorService pool = Executors.newCachedThreadPool();
        
        try(ServerSocket servidor = new ServerSocket(PORT)){
            System.out.println("Servidor TCP concurrent escoltant al port "+ PORT);
            
            while (true){
                Socket clientSocket = servidor.accept();
                pool.execute(new ClientHandler(clientSocket));
            }
        }catch (IOException e){
            System.err.println("Error critic al servidor: " e.getMessage());
        } finally{
            pool.shutdown();
        }
    }
}
