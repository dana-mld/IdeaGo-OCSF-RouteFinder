package org.example.client.presenter;

import org.example.client.view.RouteAdapter;
import org.example.client.view.RouteRow;
import org.example.client.view.VisitatorGUI;
import org.example.serverSide.server.serverModel.*;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class VisitatorPresenter extends Presenter {
    private VisitatorGUI view;

    public VisitatorPresenter(VisitatorGUI view, PersonClient client) {
        this.view = view;
        super(client);
    }

    public void updateTransportTable(List<ScheduleWithRoute> results) {
        List<RouteRow> rows = results.stream()
                .map(RouteAdapter::fromSchedule)
                .toList();

        view.showTransportList(rows);
    }

    public void searchTransport() throws IOException {
        String from = view.getDepartureCity();
        String to = view.getArrivalCity();

        if (from.isEmpty() || to.isEmpty()) {
            view.displayMessage("Please enter both departure and arrival cities.");
            return;
        }

        LocalDateTime departureAfter = view.getDate();

        boolean directOnly = view.isDirectOnly();
        boolean returnTrip = view.isReturnTrip();

        RouteSearch search = new RouteSearch(
                from,
                to,
                departureAfter,
                LocalDateTime.now(),
                directOnly,
                false
        );

        ClientRequest clientRequest = new ClientRequest("SEARCH_ROUTES", search);

        try {
            System.out.println("Searching routes: " + from + " → " + to);
            System.out.println("Departure after: " + departureAfter);
            System.out.println("Direct only: " + directOnly);

            super.personClient.sendToServer(clientRequest);
        } catch(Exception e) {
            view.displayMessage("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void handleRouteResponse(ServerResponse response) {
        System.out.println("arriving at handleRouteResponse: " + response);
        try {
            if (response.getType().equals("ROUTE_RESULTS")) {
                SearchResults results = (SearchResults) response.getData();

                updateTransportTable(results.getDirectRoutes());

                int directCount = results.getDirectRoutes().size();
                System.out.println("directCount: " + directCount);

                if (directCount == 0) {
                    view.displayMessage("No routes found for your search criteria.");
                } else {
                    view.displayMessage("Found " + directCount + " available routes.");
                }

            } else if (response.getType().equals("ERROR")) {
                view.displayMessage("Error: " + response.getData());
            }
        } catch (Exception e) {
            view.displayMessage("Error processing routes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private LocalDateTime getDepartureDateTimeFromView() {
        String dateSelection = view.getSelectedDate();

        switch (dateSelection) {
            case "today":
                return LocalDateTime.now();
            case "tomorrow":
                return LocalDateTime.now().plusDays(1);
            case "selected":

                return LocalDateTime.now().plusDays(1);
            default:
                return LocalDateTime.now();
        }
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

    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        comboBox.setFont(new Font("Arial", Font.PLAIN, 12));
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private JTextField createStyledTextField(String text, String placeholder) {
        JTextField field = new JTextField(text, 15);
        styleTextField(field);

        if (text.isEmpty() && !placeholder.isEmpty()) {
            field.setText(placeholder);
            field.setForeground(new Color(150, 150, 150));

            field.addFocusListener(new java.awt.event.FocusAdapter() {
                public void focusGained(java.awt.event.FocusEvent evt) {
                    if (field.getText().equals(placeholder)) {
                        field.setText("");
                        field.setForeground(Color.BLACK);
                    }
                }

                public void focusLost(java.awt.event.FocusEvent evt) {
                    if (field.getText().isEmpty()) {
                        field.setText(placeholder);
                        field.setForeground(new Color(150, 150, 150));
                    }
                }
            });
        }

        return field;
    }

    private void styleTextField(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setFont(new Font("Arial", Font.PLAIN, 12));
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }

    public void onAccAdded(String response) {
        view.showMessage(response);
    }

    // Alternative: Simple search without composite routes (for backward compatibility)
    public void searchSimpleTransport() throws IOException {
        String from = view.getDepartureCity();
        String to = view.getArrivalCity();
        String data = from + ";" + to;
        ClientRequest clientRequest = new ClientRequest("SEARCH_SIMPLE_ROUTES", data);

        try {
            System.out.println("In presenter. Sending simple search to server: " + clientRequest);
            super.personClient.sendToServer(clientRequest);
        } catch(Exception e) {
            view.displayMessage("Error: " + e.getMessage());
        }
    }

    public void filterTransportBy() {
        String from = view.getDepartureCity();
        // Implement filtering logic here
    }
}