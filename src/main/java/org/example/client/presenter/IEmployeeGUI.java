package org.example.client.presenter;

import org.example.serverSide.server.serverModel.Reservation;
import org.example.serverSide.server.serverModel.Route;
import org.example.serverSide.server.serverModel.Schedule;

import java.util.List;
import java.util.Map;

public interface IEmployeeGUI {

    void showRoutes(List<Route> routes);
    void showSchedules(List<Schedule> schedules);
    void showFares(List<?> fares);
    void showDiscounts(List<?> discounts);


    void showReservations(List<Reservation> reservations);

    void showMessage(String message);

    int getSelectedRouteId();
    int getSelectedScheduleId();
    int getSelectedFareId();
    int getSelectedDiscountId();

    void openEditDialog(String entityType, Map<String, Object> data);
}