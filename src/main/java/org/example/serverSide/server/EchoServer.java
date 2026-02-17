package org.example.serverSide.server;

import java.io.*;

/**
 * This class overrides some of the methods in the abstract
 * superclass in order to give more functionality to the server.
 *
 * @author Dr Timothy C. Lethbridge
 * @author Dr Robert Lagani&egrave;re
 * @author Fran&ccedil;ois B&eacute;langer
 * @author Paul Holden
 * @version July 2000
 */
public class EchoServer extends AbstractServer
{
    //Class variables *************************************************
    ChatIF serverUI;

    //Constructors ****************************************************

    /**
     * Constructs an instance of the echo server.
     *
     * @param port The port number to connect on.
     */
    public EchoServer(int port, ChatIF serverUI) throws IOException
    {
        super(port);
        this.serverUI = serverUI;
        listen();
    }

    public void handleMessageFromServerUI(String message)
    {
        if (message.startsWith("#quit"))
            quit();
        if (message.startsWith("#stop"))
        {
            if (isListening())
                stopListening();
            else
                this.serverUI.display("Cannot stop the server before it is restarted.");
            return;
        }
        if (message.startsWith("#close"))
        {
            try
            {
                this.sendToAllClients("Server shutting down. You are being disconnected.");
                close();
            }
            catch (IOException e)
            {
                this.serverUI.display("Cannot close normally. Terminating server.");
                quit();
            }
            return;
        }
        if (message.startsWith("#start"))
        {
            if (!isListening())
            {
                try
                {
                    listen();
                }
                catch(IOException e)
                {
                    this.serverUI.display("Cannot listen. Terminating server.");
                    quit();
                }
            }
            else 
            {
                this.serverUI.display("Server is already listening.");
            }
            return;
        }
        if (message.startsWith("#setport"))
        {
            if (getNumberOfClients() != 0 || isListening())
                this.serverUI.display("Cannot change the port while clients are connected or server is listening.");
            else
            {
                try 
                {
                    int port = 0;
                    port = Integer.parseInt(message.substring(9));
                    if (port < 1024 || port > 65535)
                        this.serverUI.display("Invalid port number: " + port + "   Port unchanged.");
                    else 
                    {
                        setPort(port);
                        this.serverUI.display("Port set to " + port);
                    }
                }
                catch (Exception e)
                {
                    this.serverUI.display("Invalid use of the #setport command. Port unchanged.");
                }
            }
            return;
        }
        if (message.startsWith("#getport"))
        {
            this.serverUI.display("Current port: " + getPort());
            return;
        }
        if (!(message.startsWith("#")))
        {
            this.serverUI.display("SERVER MSG> " + message);
            this.sendToAllClients( "SERVER MSG> " + message);
        }
        else
        {
            this.serverUI.display("Invalid command.");
        }
    }

    public void quit(){
        try
        {
            sendToAllClients("Server is quitting. You will be disconnected.");
            close();
            System.exit(0);
        }
        catch (IOException e)
        {
            this.serverUI.display("Cannot close normally. Terminating server.");
            e.printStackTrace();
            System.exit(1);
        }
    }

    //Instance methods ************************************************

    /**
     * This method handles any messages received from the client.
     *
     * @param msg The message received from the client.
     * @param client The connection from which the message originated.
     */
    public void handleMessageFromClient(Object msg, ConnectionToClient client)
    {
        this.serverUI.display("Message received: " + msg + " from " + client);
        this.sendToAllClients(msg);
    }

    /**
     * This method overrides the one in the superclass.  Called
     * when the server starts listening for connections.
     */
    protected void serverStarted()
    {
        this.serverUI.display("Server listening for connections on port " + getPort());
    }

    /**
     * This method overrides the one in the superclass.  Called
     * when the server stops listening for connections.
     */
    protected void serverStopped()
    {
        this.serverUI.display("Server has stopped listening for connections.");
    }



    //Class methods ***************************************************

    /**
     * This method is responsible for the creation of
     * the server instance (there is no UI in this phase).
     *
     * @param args[0] The port number to listen on.  Defaults to 5555 if no argument is entered.
     */

    /**
     * Hook method called each time a new client connection is
     * accepted. The default implementation does nothing.
     * @param client the connection connected to the client.
     */
    protected void clientConnected(ConnectionToClient client) {
        this.serverUI.display("Client connected: " + client + " to the server on port " + getPort());
    }

    /**
     * Hook method called each time a client disconnects.
     * The default implementation does nothing. The method
     * may be overridden by subclasses but should remains synchronized.
     *
     * @param client the connection with the client.
     */
    protected void clientDisconnected(ConnectionToClient client) {
        this.serverUI.display("Client disconnected!");
    }

    /**
     * Hook method called each time an exception is thrown in a
     * ConnectionToClient thread.
     * The method may be overridden by subclasses but should remains
     * synchronized.
     *
     * @param client the client that raised the exception.
     */
    protected void clientException(ConnectionToClient client, Throwable exception) {
        this.serverUI.display("Disconnection Exception: " + client.getInetAddress());
        clientDisconnected(client);
        super.clientException(client, exception);
    }
}
//End of EchoServer class
