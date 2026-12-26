package cat.jorge.netmonitor.server;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Usuario
 */
public class ClientRegistry {
    private List<ClientInfo> clientInfo = new ArrayList<>();


    public ClientRegistry() {
    }
    
    
    public synchronized void registrarClient(ClientInfo info){
        clientInfo.add(info);
    }
    
    public synchronized void eliminarClient(ClientInfo info){
        clientInfo.remove(info);

    }
    
    public synchronized int getTotalClients(){
        return clientInfo.size();
    }
    
    public synchronized List<ClientInfo> obtenirCopiaClients(){
        List<ClientInfo> copiaClientInfo = new ArrayList<>(clientInfo);
        return copiaClientInfo;
    }
    
}
