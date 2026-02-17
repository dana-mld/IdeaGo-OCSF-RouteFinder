package org.example.client.presenter;

import org.example.client.login.LoginResponse;
import org.example.client.view.LoginGUI;
import org.example.serverSide.server.serverModel.*;

import java.util.List;

public abstract class Presenter {
    public PersonClient personClient;

    public Presenter(PersonClient personClient) {
        this.personClient = personClient;

    }
    public void onLoginResponse(LoginResponse resp) {}
    public void updateTransportTable(List<ScheduleWithRoute> results) {}

    public void updateAccounts(List<AccountWithPerson> results) {
    }

    public void onDeletion(String response) {
    }

    public void onAccAdded(String response) {
    }

    public void updateCompositeRoutesTable(List<CompositeRoute> results) {

    }

    public void handleRouteResponse(ServerResponse resp) {

    }

    public void searchRoutes(String s, String s1) {
    }

    public void handleReservationResponse(ServerResponse resp) {
    }

    public void onHistoryResponse(List<String[]> history) {
    }
    public void showAddAccountDialog() {}

    public abstract void onEmployeeReservations(List<Reservation> reservations);

    public abstract void onReservationValidated(Object data);

    public abstract void onReservationCancelledByEmployee(Object data);

    public abstract void onReservationUpdated(Object data);

    public abstract void showMessage(String msg);

    public void onReservationsResonse(List<Reservation> results) {
    }

    public void onRoutes(List<Route> results) {
    }

    public void onRouteUpdate( ) {
    }

    public void onSchedules(List<Schedule> results) {
    }

    public void onSchedulesUpdate() {
    }
}
