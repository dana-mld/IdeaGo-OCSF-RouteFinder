package org.example.client.presenter;

import org.example.client.login.LoginRequest;
import org.example.client.login.LoginResponse;
import org.example.client.view.*;
import org.example.serverSide.server.serverModel.ClientRequest;
import org.example.serverSide.server.serverModel.Reservation;
import org.example.serverSide.server.serverModel.Role;
import org.example.serverSide.server.serverModel.SessionUser;

import java.util.List;

public class LoginPresenter extends Presenter {

    private final LoginGUI view;

    public LoginPresenter(LoginGUI view, PersonClient client) {
        this.view = view;
        super(client);
    }

    public void login() {
        String username = view.getUsername();
        String password = view.getPassword();

        String data = username +  ";" + password;
        ClientRequest req = new ClientRequest("LOGIN", data);

        try {
            super.personClient.sendToServer(req);
        } catch (Exception e) {
            view.showMessage("Error sending request");
        }
    }

    public void onLoginResponse(LoginResponse resp) {
        System.out.println("******onLoginResponse");
        if (!resp.isSuccess()) {
            view.showMessage(resp.getMessage());
                System.out.println("sth went wrong at login");
            return;
        }

        SessionUser user = resp.getUser();
System.out.println("role is " +user.getRoles());
        if (user.hasRole(Role.ADMIN)) {
            new AdminGUI(super.personClient, view);
        } else if (user.hasRole(Role.EMPLOYEE)) {
            new EmployeeGUI(super.personClient);
        } else if (user.hasRole(Role.CLIENT)) {
            new UserGUI(super.personClient, user);
        } else {
            view.showMessage("No valid role assigned");
            return;
        }

        view.dispose();
    }

    @Override
    public void onEmployeeReservations(List<Reservation> reservations) {

    }

    @Override
    public void onReservationValidated(Object data) {

    }

    @Override
    public void onReservationCancelledByEmployee(Object data) {

    }

    @Override
    public void onReservationUpdated(Object data) {

    }

    @Override
    public void showMessage(String msg) {

    }
}
