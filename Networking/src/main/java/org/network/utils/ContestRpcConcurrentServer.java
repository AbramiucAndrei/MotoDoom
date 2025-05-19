package org.network.utils;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.network.rpcprotocol.ChatClientRpcReflectionWorker;
import org.services.ServiceInterface;

import java.net.Socket;


public class ContestRpcConcurrentServer extends AbsConcurrentServer {
    private ServiceInterface chatServer;
    private static Logger logger = LogManager.getLogger(ContestRpcConcurrentServer.class);
    public ContestRpcConcurrentServer(int port, ServiceInterface chatServer) {
        super(port);
        this.chatServer = chatServer;
        logger.info("Chat- ChatRpcConcurrentServer");
    }

    @Override
    protected Thread createWorker(Socket client) {
       // ChatClientRpcWorker worker=new ChatClientRpcWorker(chatServer, client);
        ChatClientRpcReflectionWorker worker=new ChatClientRpcReflectionWorker(chatServer, client);

        Thread tw=new Thread(worker);
        return tw;
    }

    @Override
    public void stop(){
        logger.info("Stopping services ...");
    }
}
