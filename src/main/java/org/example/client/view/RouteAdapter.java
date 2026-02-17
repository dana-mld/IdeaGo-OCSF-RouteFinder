package org.example.client.view;

import org.example.serverSide.server.serverModel.ScheduleWithRoute;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RouteAdapter {

    public static RouteRow fromSchedule(ScheduleWithRoute schedule) {
        String route = schedule.getOrigin() + " → " + schedule.getDestination();
        String transport = switch (schedule.getTransportId() % 4) {
            case 0 -> "Train";
            case 1 -> "Bus";
            case 2 -> "Metro";
            default -> "Transport";
        };
        String departure = schedule.getDepartureTime().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
        String arrival = schedule.getArrivalTime().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
        String duration = calculateDuration(schedule.getDepartureTime(), schedule.getArrivalTime());
        String price = String.format("€%.2f", schedule.getPrice());
        String seats = "24 available";

        return new RouteRow(false, route, transport, departure, arrival, duration, price, seats);
    }

    private static String calculateDuration(LocalDateTime departure, LocalDateTime arrival) {
        Duration duration = Duration.between(departure, arrival);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        return String.format("%d:%02d", hours, minutes);
    }
}
