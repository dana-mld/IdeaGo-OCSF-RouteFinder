package org.example.client.presenter;

import org.example.client.AbstractClient;
import org.example.client.login.LoginResponse;
import org.example.client.view.VisitatorGUI;
import org.example.serverSide.server.serverModel.*;

import java.util.List;

public class PersonClient extends AbstractClient {

   // VisitatorPresenter visitatorPresenter;
    Presenter presenter;
    public PersonClient(String host, int port) {
        super(host, port);
        try {
            openConnection();
        } catch (Exception e) {
            System.out.println("Could not connect to server.");
        }
    }
    public void setPresenter(Presenter presenter) {
        this.presenter = presenter;
    }


    @Override
    protected void handleMessageFromServer(Object msg) {
        System.out.println("!!!!!!!!!!!!!!!Message from server: " + msg.toString());
        //unwrap the message from server


        if (msg instanceof LoginResponse resp) {
            System.out.println("Login Response: " + resp.getUser() + " " + resp.getMessage());
            presenter.onLoginResponse(resp);
        }
        else if (msg instanceof ServerResponse) {
            String action = ((ServerResponse) msg).getAction();
            if (action.equals("FOUND_ROUTES")) {
                List<ScheduleWithRoute> results = (List<ScheduleWithRoute>)  ((ServerResponse) msg).getData();
                System.out.println(results);
                presenter.updateTransportTable(results);
            }
            else if (action.equals("ALL_ACCOUNTS")) {
                List<AccountWithPerson> results = (List<AccountWithPerson>) ((ServerResponse) msg).getData();
                presenter.updateAccounts(results);


            }
            else if (action.equals("ACC_DELETION")) {
                String  response = (String) ((ServerResponse) msg).getData();
                presenter.onDeletion(response);


            }
            else if (action.equals("ADDED_ACC")) {
                String  response = (String) ((ServerResponse) msg).getData();
                presenter.onAccAdded(response);

            }
            else if (action.equals("ROUTE_RESULTS")) {
                ServerResponse resp = (ServerResponse) msg;
                System.out.println("in person client");
                presenter.handleRouteResponse(resp);
            }
            else if(action.equals("MAKING_RESERVATION")) {
                ServerResponse resp = (ServerResponse) msg;
                presenter.handleReservationResponse(resp);
            }
            else if(action.equals("RESERVATION_HISTORY")) {
                List <String[]> results = (List<String[]>) ((ServerResponse) msg).getData();
                presenter.onHistoryResponse(results);
            }
            else if(action.equals("RESERVATIONS")) {
                List <Reservation> results = (List<Reservation>) ((ServerResponse) msg).getData();
                presenter.onEmployeeReservations(results);
            }
            else if(action.equals("ROUTES_LIST")) {
                List <Route> results = (List<Route>) ((ServerResponse) msg).getData();
                presenter.onRoutes(results);
            }

            else if(action.equals("ROUTE_UPDATED")) {
                presenter.onRouteUpdate();
            }
            else if(action.equals("ROUTE_ADDED")) {
                presenter.onRouteUpdate();
            }
            else if(action.equals("ROUTE_DELETED")) {
                presenter.onRouteUpdate();
            }
            else if(action.equals("SCHEDULES_LIST")) {
                List  <Schedule> list = (List<Schedule>) ((ServerResponse) msg).getData();
                presenter.onSchedules(list);
            }
            else if(action.equals("SCHEDULE_ADDED")) {
                presenter.onSchedulesUpdate();
            }
            else if(action.equals("SCHEDULE_UPDATED")) {
                presenter.onSchedulesUpdate();
            }
            else if(action.equals("SCHEDULE_DELETED")) {
                presenter.onSchedulesUpdate();
            }








        }

        else System.out.println("NO instance");
    }
}