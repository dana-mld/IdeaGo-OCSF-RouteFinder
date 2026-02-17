package org.example.serverSide.server.serverController;

import org.example.serverSide.server.ConnectionToClient;
import org.example.serverSide.server.serverModel.*;
import org.example.serverSide.server.serverModel.repositories.*;

import java.io.*;

public class AppController {
   private AccountController accountController;
   private RouteController routeController;
   private ReservationController reservationController;
   public AppServer appServer;
   public RouteRepository routeRepository;
   public ScheduleController scheduleController;

    public AppController(AppServer server, ScheduleRouteRepository scheduleRepository, PersonRepository personRepository, RoleRepository roleRepository, AccountRepository accountRepository, ReservationRepository reservationRepository, ScheduleRepository simpleScheduleRepository, RouteRepository routeRepository) {
        this.appServer = server;
       this.accountController = new AccountController(accountRepository, roleRepository, personRepository);
       this.reservationController = new ReservationController(reservationRepository, simpleScheduleRepository);
       this.routeController = new RouteController(scheduleRepository, routeRepository);
       this.scheduleController = new ScheduleController(simpleScheduleRepository);
    }
    public void processRequest(ClientRequest msg, ConnectionToClient client) throws IOException {
        if (msg instanceof ClientRequest request) {
            System.out.println(request.getAction() + " " + request.getData());
            switch (request.getAction()) {
                case "SEARCH_ROUTES":
                    routeController.handleSearchRoutes(request.getData(), client);
                    break;
                case "LOGIN":
                    accountController.handleLogin(request, client);
                    break;
                case "GET_ALL_ACCOUNTS":
                    accountController.handleGetAllAccounts(request.getData(), client);
                    break;
                case "DELETE_ACCOUNT":
                    accountController.handleDeleteAccount(request, client);
                    break;
                case "UPDATE_ACCOUNT":
                    accountController.handleUpdateAccount(request, client);
                    break;
                case "ADD_ACCOUNT":
                    accountController.handleAddAccount(request, client);
                    break;
                case "MAKE_RESERVATION":
                    reservationController.handleMakeReservation(request, client);
                    break;
                case "GET_RESERVATIONS":
                    reservationController.handleGetReservationHistory(request, client);
                    break;

                case "EMP_GET_RESERVATIONS":
                    reservationController.handleGetReservations(request, client);
                    break;
                case "EMP_GET_ALL_ROUTES":
                    routeController.handleGetRoutes(request, client);
                    break;
                case "EMP_UPDATE_ROUTE":
                    routeController.handleUpdateRoute(request, client);
                    break;
                case "EMP_DELETE_ROUTE":
                    routeController.handleDeleteRoute(request, client);
                    break;
                case "EMP_ADD_ROUTE":
                    routeController.handleAddRoute(request, client);
                    break;
                case "EMP_GET_ALL_SCHEDULES":
                    scheduleController.handleGetSchedules(request, client);
                    break;
                case "EMP_ADD_SCHEDULE":
                    scheduleController.handleAddSchedule(request, client);
                    break;
                case "EMP_UPDATE_SCHEDULE":
                    scheduleController.handleUpdateSchedule(request, client);
                    break;
                case "EMP_DELETE_SCHEDULE":
                    scheduleController.handleDeleteSchedule(request, client);
                    break;








            }
        }
        else System.out.println("it is not client req");
    }





}
