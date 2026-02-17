package org.example.serverSide.server.serverView;

import org.example.serverSide.server.ChatIF;
import org.example.serverSide.server.serverController.AppController;
import org.example.serverSide.server.serverController.AppServer;
import org.example.serverSide.server.serverModel.repositories.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ServerConsole implements ChatIF {
    final public static int DEFAULT_PORT = 5555;
    AppController AppController;
    AppServer AppServer;
    PersonRepository PersonRepository;
    ScheduleRouteRepository ScRepository;
    AccountRepository AccountRepository;
    RoleRepository RoleRepository;
    ReservationRepository ReservationRepository;

    //Constructors ****************************************************
    /**
     * Constructs an instance of the ServerConsole UI.
     *
     * @param port The port to connect on.
     */
    public ServerConsole(int port)
    {
        this.AppController = new AppController(AppServer, ScRepository,  PersonRepository, RoleRepository, AccountRepository, ReservationRepository, null, null);
    }

    /**
     * This method overrides the method in the ChatIF interface.  It
     * displays a message onto the screen.
     *
     * @param message The string to be displayed.
     */

    /**
     * This method waits for input from the console.  Once it is
     * received, it sends it to the client's message handler.
     */
    public void accept()
    {
        try
        {
            BufferedReader fromConsole = new BufferedReader(new InputStreamReader(System.in));
            String message;
            while (true)
            {
                message = fromConsole.readLine();
                this.AppController.appServer.handleMessageFromServerUI(message);
            }
        }
        catch (Exception ex)
        {
            this.display("Unexpected error while reading from console!");
        }
    }

    public static void main(String[] args)
    {
        int port = 0;
        try
        {
            port = Integer.parseInt(args[0]); //Get port from command line
        }
        catch(Throwable t)
        {
            port = DEFAULT_PORT;
        }
        try
        {
            ServerConsole sc = new ServerConsole(port);
            sc.accept();
        }
        catch (Exception ex)
        {
            System.out.println("ERROR - Could not listen for clients!");
        }
    }

    @Override
    public void display(String s) {

    }
}
