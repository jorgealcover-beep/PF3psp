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
public class ClientRegistery {
    private List<ClientInfo> clientInfo;
    private static final AtomicInteger contador = new AtomicInteger(0);

    public ClientRegistery() {
    }
    
    
    public synchronized void registrarClient(ClientInfo info){
        clientInfo.add(info);
        contador.incrementAndGet();
    }
    
    public synchronized void eliminarClient(ClientInfo info){
        clientInfo.remove(info);
        contador.decrementAndGet();
    }
    
    public synchronized int getTotalClients(){
        return contador.get();
    }
    
    public synchronized List<ClientInfo> obtenirCopiaClients(){
        List<ClientInfo> copiaClientInfo = new ArrayList<>(clientInfo);
        return copiaClientInfo;
    }
    
}
