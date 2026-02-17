package org.example.serverSide.server.serverController;

import org.example.serverSide.server.AbstractServer;
import org.example.serverSide.server.ConnectionToClient;
import org.example.serverSide.server.serverModel.ClientRequest;

import java.io.IOException;

public class AppServer extends AbstractServer {
    private AppController controller;


    public AppServer(int port) {
        super(port);
    }

    public void setController(AppController controller) {
        this.controller = controller;
    }

    @Override
    protected void listeningException(Throwable exception) {
        System.out.println("Server Listening Error: " + exception.getMessage());
        exception.printStackTrace();
    }

    @Override
    protected void clientException(ConnectionToClient client, Throwable exception) {
        System.out.println("Client Connection Error: " + exception.getMessage());
        exception.printStackTrace();
    }

    @Override

    protected void handleMessageFromClient(Object msg, ConnectionToClient client) throws IOException {
System.out.println("handleMessageFromClient");
        System.out.println("Received Object Class: " + msg.getClass().getName());
        System.out.println("Local Class Name: " + ClientRequest.class.getName());
        System.out.println("Are they the same? " + (msg.getClass() == ClientRequest.class));
        controller.processRequest((ClientRequest) msg, client);
    }

    public void handleMessageFromServerUI(String message) {
        System.out.println("Message from serverui " + message);
    }
}