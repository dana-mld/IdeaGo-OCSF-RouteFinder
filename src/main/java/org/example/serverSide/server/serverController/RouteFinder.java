package org.example.serverSide.server.serverController;

import org.example.serverSide.server.serverModel.RouteSegment;

import java.util.*;
import java.util.stream.Collectors;

public class RouteFinder {

    public static List<RouteSegment> findRoutes(List<RouteSegment> allSegments,
                                                String requestedOrigin,
                                                String requestedDestination) {

        List<RouteSegment> foundRoutes = new ArrayList<>();


        Map<Integer, List<RouteSegment>> groupedBySchedule = allSegments.stream()
                .collect(Collectors.groupingBy(s -> s.getRouteId()));

        for (List<RouteSegment> segments : groupedBySchedule.values()) {
            RouteSegment startPart = null;
            RouteSegment endPart = null;

            for (RouteSegment s : segments) {
                if (s.getOriginStop().equalsIgnoreCase(requestedOrigin)) {
                    startPart = s;
                }
                if (s.getDestinationStop().equalsIgnoreCase(requestedDestination)) {
                    endPart = s;
                }
            }

            if (startPart != null && endPart != null && startPart.getOriginStopOrder() < endPart.getDestinationStopOrder()) {
                foundRoutes.add(startPart);
            }
        }

        return foundRoutes;
    }
}