package org.example.client.presenter;

import org.example.serverSide.server.serverModel.ClientRequest;
import org.example.serverSide.server.serverModel.Reservation;
import org.example.serverSide.server.serverModel.Route;
import org.example.serverSide.server.serverModel.Schedule;

import javax.swing.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;


public class EmployeePresenter extends Presenter {

    private final IEmployeeGUI view;

    public EmployeePresenter(IEmployeeGUI view, PersonClient client) {
        super(client);
        this.view = view;
    }


    // ROUTES (CRUD)

    public void loadRoutes() {
        try {
            personClient.sendToServer(new ClientRequest("EMP_GET_ALL_ROUTES", null));
        } catch (IOException e) {
            view.showMessage("Error loading routes: " + e.getMessage());
        }
    }

    public void addRouteDialog() {
        JTextField fromField = new JTextField();
        JTextField toField = new JTextField();
        JTextField distField = new JTextField();

        Object[] msg = {
                "From:", fromField,
                "To:", toField,
                "Distance (km):", distField
        };

        int opt = JOptionPane.showConfirmDialog(null, msg, "Add Route", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        String from = fromField.getText().trim();
        String to = toField.getText().trim();
        double dist = parseDoubleSafe(distField.getText());

        if (from.isEmpty() || to.isEmpty()) {
            view.showMessage("From/To cannot be empty.");
            return;
        }
        if (dist <= 0) {
            view.showMessage("Distance must be > 0.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("origin", from);
        data.put("destination", to);
        data.put("distanceKm", dist);

        try {
            personClient.sendToServer(new ClientRequest("EMP_ADD_ROUTE", data));
        } catch (IOException e) {
            view.showMessage("Error sending add route: " + e.getMessage());
        }
    }

    public void editRouteDialog(int routeId) {
        if (routeId <= 0) {
            view.showMessage("Select a route first.");
            return;
        }

        JTextField fromField = new JTextField();
        JTextField toField = new JTextField();
        JTextField distField = new JTextField();

        Object[] msg = {
                "Route ID: " + routeId,
                "New From:", fromField,
                "New To:", toField,
                "New Distance (km):", distField
        };

        int opt = JOptionPane.showConfirmDialog(null, msg, "Edit Route", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        String from = fromField.getText().trim();
        String to = toField.getText().trim();
        double dist = parseDoubleSafe(distField.getText());

        // poti permite edit partial: daca user lasa gol, nu schimba; dar pt simplu validam complet
        if (from.isEmpty() || to.isEmpty()) {
            view.showMessage("From/To cannot be empty.");
            return;
        }
        if (dist <= 0) {
            view.showMessage("Distance must be > 0.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("routeId", routeId);
        data.put("origin", from);
        data.put("destination", to);
        data.put("distanceKm", dist);

        try {
            personClient.sendToServer(new ClientRequest("EMP_UPDATE_ROUTE", data));
        } catch (IOException e) {
            view.showMessage("Error sending update route: " + e.getMessage());
        }
    }


    public void deleteRoute(int routeId) {
        if (routeId <= 0) {
            view.showMessage("Select a route first.");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(null,
                "Delete route #" + routeId + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try {
            personClient.sendToServer(new ClientRequest("EMP_DELETE_ROUTE", routeId));
        } catch (IOException e) {
            view.showMessage("Error sending delete route: " + e.getMessage());
        }
    }

    // Callback: chemat de PersonClient cand vine lista
    public void onRoutes(List <Route> list) {

            view.showRoutes(list);

    }
    public void onRouteUpdate() {
       loadRoutes();
    }

    @Override
    public void onSchedulesUpdate() {
loadSchedules();    }
// SCHEDULES / CURSE (CRUD)

    public void loadSchedules() {
        try {
            personClient.sendToServer(new ClientRequest("EMP_GET_ALL_SCHEDULES", null));
        } catch (IOException e) {
            view.showMessage("Error loading schedules: " + e.getMessage());
        }
    }

    public void addScheduleDialog() {
        JTextField routeIdField = new JTextField();
        JTextField transportIdField = new JTextField();
        JTextField depField = new JTextField("2026-01-01T10:00");
        JTextField arrField = new JTextField("2026-01-01T12:00");
        JTextField priceField = new JTextField("10.50");

        Object[] msg = {
                "Route ID:", routeIdField,
                "Transport ID:", transportIdField,
                "Departure (yyyy-MM-ddTHH:mm):", depField,
                "Arrival (yyyy-MM-ddTHH:mm):", arrField,
                "Price:", priceField
        };

        int opt = JOptionPane.showConfirmDialog(null, msg, "Add Schedule", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        int routeId = parseIntSafe(routeIdField.getText());
        int transportId = parseIntSafe(transportIdField.getText());
        LocalDateTime dep = parseDateTimeSafe(depField.getText());
        LocalDateTime arr = parseDateTimeSafe(arrField.getText());
        BigDecimal price = parseBigDecimalSafe(priceField.getText());

        if (routeId <= 0 || transportId <= 0 || dep == null || arr == null || price == null) {
            view.showMessage("Invalid data. Check IDs, datetime, price.");
            return;
        }
        if (arr.isBefore(dep)) {
            view.showMessage("Arrival must be after departure.");
            return;
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            view.showMessage("Price must be > 0.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("routeId", routeId);
        data.put("transportId", transportId);
        data.put("departureTime", dep);
        data.put("arrivalTime", arr);
        data.put("price", price);

        try {
            personClient.sendToServer(new ClientRequest("EMP_ADD_SCHEDULE", data));
        } catch (IOException e) {
            view.showMessage("Error sending add schedule: " + e.getMessage());
        }
    }

    public void editScheduleDialog(int scheduleId) {
        if (scheduleId <= 0) {
            view.showMessage("Select a schedule first.");
            return;
        }

        JTextField routeIdField = new JTextField();
        JTextField transportIdField = new JTextField();
        JTextField depField = new JTextField("2026-01-01T10:00");
        JTextField arrField = new JTextField("2026-01-01T12:00");
        JTextField priceField = new JTextField("10.50");

        Object[] msg = {
                "Schedule ID: " + scheduleId,
                "Route ID:", routeIdField,
                "Transport ID:", transportIdField,
                "Departure (yyyy-MM-ddTHH:mm):", depField,
                "Arrival (yyyy-MM-ddTHH:mm):", arrField,
                "Price:", priceField
        };

        int opt = JOptionPane.showConfirmDialog(null, msg, "Edit Schedule", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        int routeId = parseIntSafe(routeIdField.getText());
        int transportId = parseIntSafe(transportIdField.getText());
        LocalDateTime dep = parseDateTimeSafe(depField.getText());
        LocalDateTime arr = parseDateTimeSafe(arrField.getText());
        BigDecimal price = parseBigDecimalSafe(priceField.getText());

        if (routeId <= 0 || transportId <= 0 || dep == null || arr == null || price == null) {
            view.showMessage("Invalid data. Check IDs, datetime, price.");
            return;
        }
        if (arr.isBefore(dep)) {
            view.showMessage("Arrival must be after departure.");
            return;
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            view.showMessage("Price must be > 0.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("scheduleId", scheduleId);
        data.put("routeId", routeId);
        data.put("transportId", transportId);
        data.put("departureTime", dep);
        data.put("arrivalTime", arr);
        data.put("price", price);

        try {
            personClient.sendToServer(new ClientRequest("EMP_UPDATE_SCHEDULE", data));
        } catch (IOException e) {
            view.showMessage("Error sending update schedule: " + e.getMessage());
        }
    }

    public void deleteSchedule(int scheduleId) {
        if (scheduleId <= 0) {
            view.showMessage("Select a schedule first.");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(null,
                "Delete schedule #" + scheduleId + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try {
            personClient.sendToServer(new ClientRequest("EMP_DELETE_SCHEDULE", scheduleId));
        } catch (IOException e) {
            view.showMessage("Error sending delete schedule: " + e.getMessage());
        }
    }

    public void onSchedules(List <Schedule> list) {

            view.showSchedules(list);

    }

    // TARIFE (CRUD)



    public void addFareDialog() {
        view.showMessage("Tarife: ai nevoie de tabel + repository/controller pe server. (Request: EMP_ADD_FARE)");
    }

    public void editFareDialog(int fareId) {
        if (fareId <= 0) { view.showMessage("Select a fare first."); return; }
        view.showMessage("Tarife: ai nevoie de server. (Request: EMP_UPDATE_FARE)");
    }

    public void deleteFare(int fareId) {
        if (fareId <= 0) { view.showMessage("Select a fare first."); return; }
        view.showMessage("Tarife: ai nevoie de server. (Request: EMP_DELETE_FARE)");
    }


    public void onFares(Object payload) {
        if (payload instanceof List<?> list) {
            view.showFares(list);
        } else {
            view.showMessage(String.valueOf(payload));
        }
    }

    // DISCOUNTS / REDUCERI (CRUD)

    public void loadDiscounts() {
        try {
            personClient.sendToServer(new ClientRequest("EMP_GET_ALL_DISCOUNTS", null));
        } catch (IOException e) {
            view.showMessage("Error loading discounts: " + e.getMessage());
        }
    }

    public void addDiscountDialog() {
        view.showMessage("Reduceri: ai nevoie de tabel + repository/controller pe server. (Request: EMP_ADD_DISCOUNT)");
    }

    public void editDiscountDialog(int discountId) {
        if (discountId <= 0) { view.showMessage("Select a discount first."); return; }
        view.showMessage("Reduceri: ai nevoie de server. (Request: EMP_UPDATE_DISCOUNT)");
    }

    public void deleteDiscount(int discountId) {
        if (discountId <= 0) { view.showMessage("Select a discount first."); return; }
        view.showMessage("Reduceri: ai nevoie de server. (Request: EMP_DELETE_DISCOUNT)");
    }

    public void onDiscounts(Object payload) {
        if (payload instanceof List<?> list) {
            view.showDiscounts(list);
        } else {
            view.showMessage(String.valueOf(payload));
        }
    }


    public void loadReservationsByClientDialog() {
        JTextField clientIdField = new JTextField();

        Object[] msg = {"Client ID:", clientIdField};
        int option = JOptionPane.showConfirmDialog(null, msg, "View client reservations", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) return;

        int clientId = parseIntSafe(clientIdField.getText());
        if (clientId <= 0) {
            view.showMessage("Client ID invalid.");
            return;
        }

        try {
            personClient.sendToServer(new ClientRequest("EMP_GET_RESERVATIONS", clientId));
        } catch (IOException e) {
            view.showMessage("Error sending request: " + e.getMessage());
        }
    }

    @Override
    public void onEmployeeReservations(List<Reservation> reservations) {
        view.showReservations(reservations);
        if (reservations == null || reservations.isEmpty()) {
            view.showMessage("Nu există rezervări pentru criteriul ales.");
        }
    }

    @Override
    public void onReservationValidated(Object data) {
        view.showMessage(String.valueOf(data));
    }

    @Override
    public void onReservationCancelledByEmployee(Object data) {
        view.showMessage(String.valueOf(data));
    }

    @Override
    public void onReservationUpdated(Object data) {
        view.showMessage(String.valueOf(data));
    }

    @Override
    public void showMessage(String msg) {
        view.showMessage(msg);
    }

    // HELPERS

    private int parseIntSafe(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return -1; }
    }

    private double parseDoubleSafe(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return -1; }
    }

    private LocalDateTime parseDateTimeSafe(String s) {
        try { return LocalDateTime.parse(s.trim()); } catch (Exception e) { return null; }
    }

    private BigDecimal parseBigDecimalSafe(String s) {
        try { return new BigDecimal(s.trim()); } catch (Exception e) { return null; }
    }
}