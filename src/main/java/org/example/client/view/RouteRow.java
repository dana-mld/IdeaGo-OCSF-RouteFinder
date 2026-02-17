package org.example.client.view;

public record RouteRow(
        boolean selected,
        String route,
        String transport,
        String departure,
        String arrival,
        String duration,
        String price,
        String seatsAvailable
) {}
