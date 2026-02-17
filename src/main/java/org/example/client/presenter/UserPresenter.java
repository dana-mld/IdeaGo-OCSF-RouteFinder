package org.example.client.presenter;

import org.example.client.view.RouteAdapter;
import org.example.client.view.RouteRow;
import org.example.client.view.UserGUI;
import org.example.serverSide.server.serverModel.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class UserPresenter extends Presenter {
    private final UserGUI view;
    private SessionUser su;

    public UserPresenter(UserGUI view, PersonClient client, SessionUser su) {
        this.view = view;
        this.su = su;
        super(client);
    }

    // For backward compatibility - calls the new searchTransport method
    public void searchRoutes(String from, String to) {
        try {
            searchTransport();
        } catch (IOException e) {
            view.showMessage("Error: " + e.getMessage());
        }
    }


    public void reserveSelected(int scheduleId) {
        if (scheduleId == -1) return;

        try {
            // You might want to include passenger count and class
            LocalDateTime now = LocalDateTime.now();
            Reservation request = new Reservation(
                    0,
                    su.getAccountId(),

                    scheduleId,
                    view.getPassengerCount(),
                   now
            );

            super.personClient.sendToServer(new ClientRequest("MAKE_RESERVATION", request));
        } catch (IOException e) {
            view.showMessage("Error sending reservation request: " + e.getMessage());
        }
    }

    public void onReservationResponse(String message) {
        view.showMessage(message);
        // Refresh current reservations after making a new reservation
     //   showReservationHistory();
    }

    public void showReservationHistory(SessionUser user) {
        try {
            super.personClient.sendToServer(new ClientRequest("GET_RESERVATIONS", user.getAccountId()));
        } catch (IOException e) {
            view.showMessage("Error sending history request: " + e.getMessage());
        }
    }

    public void onHistoryResponse(List<String[]> history) {
        System.out.println("=== DEBUG: onHistoryResponse called ===");
        System.out.println("Received history: " + (history == null ? "NULL" : "not null"));

        if (history != null) {
            System.out.println("History size: " + history.size());

            if (history.isEmpty()) {
                System.out.println("History list is EMPTY - no reservations found");
            } else {
                System.out.println("First 3 entries:");
                for (int i = 0; i < Math.min(history.size(), 3); i++) {
                    String[] entry = history.get(i);
                    System.out.println("  Entry " + i + ":");
                    for (int j = 0; j < entry.length; j++) {
                        System.out.println("    [" + j + "] = " + (entry[j] != null ? entry[j] : "null"));
                    }
                }
            }
        }

        view.showHistory(history);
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

    public void updateTransportTable(List<ScheduleWithRoute> results) {
        List<RouteRow> rows = results.stream()
                .map(RouteAdapter::fromSchedule)
                .toList();

        view.showTransportList(rows);
    }

    // New method to update composite routes table


    public void searchTransport() throws IOException {
        String from = view.getDepartureCity();
        String to = view.getArrivalCity();

        if (from.isEmpty() || to.isEmpty()) {
            view.displayMessage("Please enter both departure and arrival cities.");
            return;
        }

        LocalDateTime departureAfter = getDepartureDateTimeFromView();

        boolean directOnly = view.isDirectOnly();
        boolean showMultiLeg = view.showMultiLeg();

        RouteSearch search = new RouteSearch(
                from,
                to,
                departureAfter,
                departureAfter.plusDays(1),
                directOnly,
                showMultiLeg
        );

        ClientRequest clientRequest = new ClientRequest("SEARCH_ROUTES", search);

        try {
            System.out.println("Searching routes: " + from + " → " + to);
            System.out.println("Departure after: " + departureAfter);
            System.out.println("Direct only: " + directOnly + ", Show multi-leg: " + showMultiLeg);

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
                System.out.println("Direct routes: " + results.getDirectRoutes().size());
                System.out.println("Composite routes: " + results.getCompositeRoutes().size());

                updateTransportTable(results.getDirectRoutes());
                updateCompositeRoutesTable(results.getCompositeRoutes());

                int directCount = results.getDirectRoutes().size();
                int compositeCount = results.getCompositeRoutes().size();

                if (directCount == 0 && compositeCount == 0) {
                    view.displayMessage("No routes found matching your criteria.");
                } else {
                    String message = "Found " + directCount + " direct route" + (directCount != 1 ? "s" : "");
                    if (compositeCount > 0) {
                        message += " and " + compositeCount + " multi-leg route" + (compositeCount != 1 ? "s" : "");
                    }
                    view.displayMessage(message);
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
        return view.getSelectedDateTime();
    }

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
        String to = view.getArrivalCity();

        if (!from.isEmpty() && !to.isEmpty()) {
            try {
                searchTransport();
            } catch (IOException e) {
                view.displayMessage("Error: " + e.getMessage());
            }
        }
    }

    public void updateWelcomeMessage(String username) {
        view.updateWelcomeMessage(username);
    }
}

