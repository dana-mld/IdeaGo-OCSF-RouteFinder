package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.serverModel.ScheduleWithRoute;
import org.example.serverSide.server.serverModel.CompositeRoute;

import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;

public class ScheduleRouteRepository extends Repository {

    public ScheduleRouteRepository(Connection connection) {
        super(connection);
    }

    public void checkTimeZone() {
        try {
            String sql = "SELECT NOW() as db_time, CURDATE() as db_date, @@system_time_zone as tz";
            try (Statement stmt = connection.createStatement()) {
                ResultSet rs = stmt.executeQuery(sql);
                if (rs.next()) {
                    System.out.println("Database time: " + rs.getTimestamp("db_time"));
                    System.out.println("Database date: " + rs.getDate("db_date"));
                    System.out.println("DB Timezone: " + rs.getString("tz"));
                    System.out.println("Application time: " + LocalDateTime.now());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ScheduleWithRoute> findByRouteStops(String origin, String destination) {
        return findByRouteStops(origin, destination, null, null);
    }

    public List<ScheduleWithRoute> findByRouteStops(String origin, String destination,
                                                    LocalDateTime afterTime, LocalDateTime now) {
        origin = origin.trim();
        destination = destination.trim();

        List<ScheduleWithRoute> schedules = new ArrayList<>();

        String sql = """
        SELECT DISTINCT s.schedule_id, s.transport_id, s.departure_time, s.arrival_time, s.price,
               r.origin, r.destination, r.route_id
        FROM `schedule` s
        JOIN Route r ON s.route_id = r.route_id
        WHERE (
            (UPPER(r.origin) = UPPER(?) AND UPPER(r.destination) = UPPER(?))
            OR
            EXISTS (
                SELECT 1
                FROM RouteStop rs1
                JOIN RouteStop rs2 ON rs1.route_id = rs2.route_id
                WHERE rs1.route_id = r.route_id
                  AND UPPER(rs1.location) = UPPER(?)
                  AND UPPER(rs2.location) = UPPER(?)
                  AND rs1.stop_order < rs2.stop_order
            )
        )
    """;

        if (afterTime != null) {
            sql += " AND s.departure_time >= ?";
        }


        sql += " ORDER BY s.departure_time";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            int paramIndex = 1;
            stmt.setString(paramIndex++, origin);
            stmt.setString(paramIndex++, destination);
            stmt.setString(paramIndex++, origin);
            stmt.setString(paramIndex++, destination);

            if (afterTime != null) {
                stmt.setTimestamp(paramIndex++, Timestamp.valueOf(afterTime));
            }


            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                schedules.add(new ScheduleWithRoute(
                        rs.getInt("schedule_id"),
                        rs.getInt("transport_id"),
                        rs.getTimestamp("departure_time").toLocalDateTime(),
                        rs.getTimestamp("arrival_time").toLocalDateTime(),
                        rs.getBigDecimal("price"),
                        rs.getString("origin"),
                        rs.getString("destination"),
                        rs.getInt("route_id")
                ));
            }

            System.out.println("✓ Found " + schedules.size() + " routes from '" + origin +
                    "' to '" + destination + "'");

        } catch (SQLException e) {
            System.err.println("✗ Error in findByRouteStops: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        return schedules;
    }


    public List<CompositeRoute> findCompositeRoutes(String origin, String destination,
                                                    LocalDateTime afterTime,
                                                    int maxLegs,
                                                    int maxWaitMinutes) {
        System.out.printf("\n🔍 COMPOSITE ROUTE SEARCH: %s → %s%n", origin, destination);
        System.out.printf("   Start after: %s, Max legs: %d, Max wait: %d min%n",
                afterTime, maxLegs, maxWaitMinutes);

        List<CompositeRoute> compositeRoutes = new ArrayList<>();

        try {
            if (maxLegs == 1) {
                compositeRoutes = findDirectRoutes(origin, destination, afterTime);
            } else if (maxLegs >= 2) {
                compositeRoutes.addAll(findTwoLegRoutes(origin, destination, afterTime, maxWaitMinutes));

                if (maxLegs >= 3) {
                    compositeRoutes.addAll(findThreeLegRoutes(origin, destination, afterTime, maxWaitMinutes));
                }
            }

            compositeRoutes.sort(Comparator
                    .comparing(CompositeRoute::getTotalPrice)
                    .thenComparing(CompositeRoute::getTotalDuration));

            System.out.printf("   Found %d composite routes%n", compositeRoutes.size());

        } catch (SQLException e) {
            System.err.printf("   Error finding composite routes: %s%n", e.getMessage());
            throw new DataAccessException("Error finding composite routes", e);
        }

        return compositeRoutes;
    }

    private List<CompositeRoute> findDirectRoutes(String origin, String destination,
                                                  LocalDateTime afterTime) throws SQLException {
        List<CompositeRoute> routes = new ArrayList<>();

        String sql = """
        SELECT s.schedule_id, s.transport_id, s.departure_time, s.arrival_time, s.price,
               r.origin, r.destination, r.route_id
        FROM Schedule s
        JOIN Route r ON s.route_id = r.route_id
        WHERE r.origin = ? 
          AND r.destination = ?
          AND s.departure_time >= ?
        ORDER BY s.price, s.departure_time
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, origin);
            stmt.setString(2, destination);
            stmt.setTimestamp(3, Timestamp.valueOf(afterTime));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ScheduleWithRoute leg = extractScheduleWithRoute(rs);
                CompositeRoute route = new CompositeRoute(List.of(leg));
                routes.add(route);
            }
        }

        return routes;
    }

    private List<CompositeRoute> findTwoLegRoutes(String origin, String destination,
                                                  LocalDateTime afterTime,
                                                  int maxWaitMinutes) throws SQLException {
        List<CompositeRoute> routes = new ArrayList<>();

        String sql = """
        SELECT 
            s1.schedule_id as leg1_schedule_id,
            s1.transport_id as leg1_transport_id,
            s1.departure_time as leg1_departure,
            s1.arrival_time as leg1_arrival,
            s1.price as leg1_price,
            r1.origin as leg1_origin,
            r1.destination as leg1_destination,
            r1.route_id as leg1_route_id,
            
            s2.schedule_id as leg2_schedule_id,
            s2.transport_id as leg2_transport_id,
            s2.departure_time as leg2_departure,
            s2.arrival_time as leg2_arrival,
            s2.price as leg2_price,
            r2.origin as leg2_origin,
            r2.destination as leg2_destination,
            r2.route_id as leg2_route_id,
            
            TIMESTAMPDIFF(MINUTE, s1.arrival_time, s2.departure_time) as wait_minutes,
            (s1.price + s2.price) as total_price
            
        FROM Schedule s1
        JOIN Route r1 ON s1.route_id = r1.route_id
        JOIN Schedule s2 ON r1.destination = (SELECT origin FROM Route WHERE route_id = s2.route_id)
        JOIN Route r2 ON s2.route_id = r2.route_id
        
        WHERE r1.origin = ? 
          AND r2.destination = ?
          AND s1.departure_time >= ?
          
          AND s2.departure_time > DATE_ADD(s1.arrival_time, INTERVAL 15 MINUTE)
          AND s2.departure_time <= DATE_ADD(s1.arrival_time, INTERVAL ? MINUTE)
        
        ORDER BY total_price ASC, 
                 TIMESTAMPDIFF(MINUTE, s1.departure_time, s2.arrival_time) ASC
        LIMIT 100
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, origin);
            stmt.setString(2, destination);
            stmt.setTimestamp(3, Timestamp.valueOf(afterTime));
            stmt.setInt(4, maxWaitMinutes);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ScheduleWithRoute leg1 = new ScheduleWithRoute(
                        rs.getInt("leg1_schedule_id"),
                        rs.getInt("leg1_transport_id"),
                        rs.getTimestamp("leg1_departure").toLocalDateTime(),
                        rs.getTimestamp("leg1_arrival").toLocalDateTime(),
                        rs.getBigDecimal("leg1_price"),
                        rs.getString("leg1_origin"),
                        rs.getString("leg1_destination"),
                        rs.getInt("leg1_route_id")
                );

                ScheduleWithRoute leg2 = new ScheduleWithRoute(
                        rs.getInt("leg2_schedule_id"),
                        rs.getInt("leg2_transport_id"),
                        rs.getTimestamp("leg2_departure").toLocalDateTime(),
                        rs.getTimestamp("leg2_arrival").toLocalDateTime(),
                        rs.getBigDecimal("leg2_price"),
                        rs.getString("leg2_origin"),
                        rs.getString("leg2_destination"),
                        rs.getInt("leg2_route_id")
                );

                CompositeRoute route = new CompositeRoute(List.of(leg1, leg2));
                routes.add(route);

                long waitMinutes = rs.getLong("wait_minutes");
                System.out.printf("   Found 2-leg route: %s → %s → %s (wait: %d min, total: %.2f€)%n",
                        leg1.getOrigin(), leg1.getDestination(), leg2.getDestination(),
                        waitMinutes, rs.getBigDecimal("total_price"));
            }
        }

        return routes;
    }

    private List<CompositeRoute> findThreeLegRoutes(String origin, String destination,
                                                    LocalDateTime afterTime,
                                                    int maxWaitMinutes) throws SQLException {
        List<CompositeRoute> routes = new ArrayList<>();

        String sql = """
        SELECT 
            -- Leg 1
            s1.schedule_id as leg1_schedule_id,
            s1.transport_id as leg1_transport_id,
            s1.departure_time as leg1_departure,
            s1.arrival_time as leg1_arrival,
            s1.price as leg1_price,
            r1.origin as leg1_origin,
            r1.destination as leg1_destination,
            r1.route_id as leg1_route_id,
            
            -- Leg 2
            s2.schedule_id as leg2_schedule_id,
            s2.transport_id as leg2_transport_id,
            s2.departure_time as leg2_departure,
            s2.arrival_time as leg2_arrival,
            s2.price as leg2_price,
            r2.origin as leg2_origin,
            r2.destination as leg2_destination,
            r2.route_id as leg2_route_id,
            
            -- Leg 3
            s3.schedule_id as leg3_schedule_id,
            s3.transport_id as leg3_transport_id,
            s3.departure_time as leg3_departure,
            s3.arrival_time as leg3_arrival,
            s3.price as leg3_price,
            r3.origin as leg3_origin,
            r3.destination as leg3_destination,
            r3.route_id as leg3_route_id,
            
            -- Wait times
            TIMESTAMPDIFF(MINUTE, s1.arrival_time, s2.departure_time) as wait1_minutes,
            TIMESTAMPDIFF(MINUTE, s2.arrival_time, s3.departure_time) as wait2_minutes,
            (s1.price + s2.price + s3.price) as total_price
            
        FROM Schedule s1
        JOIN Route r1 ON s1.route_id = r1.route_id
        JOIN Schedule s2 ON r1.destination = (SELECT origin FROM Route WHERE route_id = s2.route_id)
        JOIN Route r2 ON s2.route_id = r2.route_id
        JOIN Schedule s3 ON r2.destination = (SELECT origin FROM Route WHERE route_id = s3.route_id)
        JOIN Route r3 ON s3.route_id = r3.route_id
        
        WHERE r1.origin = ? 
          AND r3.destination = ?
          AND s1.departure_time >= ?
          
          -- Valid wait times between legs
          AND s2.departure_time > DATE_ADD(s1.arrival_time, INTERVAL 15 MINUTE)
          AND s2.departure_time <= DATE_ADD(s1.arrival_time, INTERVAL ? MINUTE)
          AND s3.departure_time > DATE_ADD(s2.arrival_time, INTERVAL 15 MINUTE)
          AND s3.departure_time <= DATE_ADD(s2.arrival_time, INTERVAL ? MINUTE)
        
        ORDER BY total_price ASC, 
                 TIMESTAMPDIFF(MINUTE, s1.departure_time, s3.arrival_time) ASC
        LIMIT 100
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, origin);
            stmt.setString(2, destination);
            stmt.setTimestamp(3, Timestamp.valueOf(afterTime));
            stmt.setInt(4, maxWaitMinutes);
            stmt.setInt(5, maxWaitMinutes);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ScheduleWithRoute leg1 = createScheduleFromResultSet(rs, 1);
                ScheduleWithRoute leg2 = createScheduleFromResultSet(rs, 2);
                ScheduleWithRoute leg3 = createScheduleFromResultSet(rs, 3);

                CompositeRoute route = new CompositeRoute(List.of(leg1, leg2, leg3));
                routes.add(route);

                long wait1 = rs.getLong("wait1_minutes");
                long wait2 = rs.getLong("wait2_minutes");
                System.out.printf("   Found 3-leg route: %s → %s → %s → %s (waits: %d+%d min, total: %.2f€)%n",
                        leg1.getOrigin(), leg1.getDestination(),
                        leg2.getDestination(), leg3.getDestination(),
                        wait1, wait2, rs.getBigDecimal("total_price"));
            }
        }

        return routes;
    }

    private ScheduleWithRoute createScheduleFromResultSet(ResultSet rs, int legNumber) throws SQLException {
        String prefix = "leg" + legNumber + "_";

        return new ScheduleWithRoute(
                rs.getInt(prefix + "schedule_id"),
                rs.getInt(prefix + "transport_id"),
                rs.getTimestamp(prefix + "departure").toLocalDateTime(),
                rs.getTimestamp(prefix + "arrival").toLocalDateTime(),
                rs.getBigDecimal(prefix + "price"),
                rs.getString(prefix + "origin"),
                rs.getString(prefix + "destination"),
                rs.getInt(prefix + "route_id")
        );
    }

    private ScheduleWithRoute extractScheduleWithRoute(ResultSet rs) throws SQLException {
        return new ScheduleWithRoute(
                rs.getInt("schedule_id"),
                rs.getInt("transport_id"),
                rs.getTimestamp("departure_time").toLocalDateTime(),
                rs.getTimestamp("arrival_time").toLocalDateTime(),
                rs.getBigDecimal("price"),
                rs.getString("origin"),
                rs.getString("destination"),
                rs.getInt("route_id")
        );
    }

    public List<CompositeRoute> findCompositeRoutesVia(String origin, String destination,
                                                       String viaCity,
                                                       LocalDateTime afterTime,
                                                       int maxWaitMinutes) {
        System.out.printf("\n🔍 COMPOSITE ROUTE SEARCH VIA: %s → %s → %s%n",
                origin, viaCity, destination);

        List<CompositeRoute> routes = new ArrayList<>();

        try {
            List<ScheduleWithRoute> firstLegs = findSchedules(origin, viaCity, afterTime);

            for (ScheduleWithRoute firstLeg : firstLegs) {
                LocalDateTime minDeparture = firstLeg.getArrivalTime().plusMinutes(15);
                LocalDateTime maxDeparture = firstLeg.getArrivalTime().plusMinutes(maxWaitMinutes);

                List<ScheduleWithRoute> secondLegs = findSchedulesBetween(
                        viaCity, destination, minDeparture, maxDeparture);

                for (ScheduleWithRoute secondLeg : secondLegs) {
                    CompositeRoute route = new CompositeRoute(List.of(firstLeg, secondLeg));
                    routes.add(route);
                }
            }

            routes.sort(Comparator
                    .comparing(CompositeRoute::getTotalPrice)
                    .thenComparing(CompositeRoute::getTotalDuration));

            System.out.printf("   Found %d routes via %s%n", routes.size(), viaCity);

        } catch (SQLException e) {
            System.err.printf("   Error finding routes via %s: %s%n", viaCity, e.getMessage());
            throw new DataAccessException("Error finding routes via " + viaCity, e);
        }

        return routes;
    }

    private List<ScheduleWithRoute> findSchedules(String origin, String destination,
                                                  LocalDateTime afterTime) throws SQLException {
        List<ScheduleWithRoute> schedules = new ArrayList<>();

        String sql = """
        SELECT s.schedule_id, s.transport_id, s.departure_time, s.arrival_time, s.price,
               r.origin, r.destination, r.route_id
        FROM Schedule s
        JOIN Route r ON s.route_id = r.route_id
        WHERE r.origin = ? 
          AND r.destination = ?
          AND s.departure_time >= ?
        ORDER BY s.departure_time
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, origin);
            stmt.setString(2, destination);
            stmt.setTimestamp(3, Timestamp.valueOf(afterTime));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                schedules.add(extractScheduleWithRoute(rs));
            }
        }

        return schedules;
    }

    private List<ScheduleWithRoute> findSchedulesBetween(String origin, String destination,
                                                         LocalDateTime minDeparture,
                                                         LocalDateTime maxDeparture) throws SQLException {
        List<ScheduleWithRoute> schedules = new ArrayList<>();

        String sql = """
        SELECT s.schedule_id, s.transport_id, s.departure_time, s.arrival_time, s.price,
               r.origin, r.destination, r.route_id
        FROM Schedule s
        JOIN Route r ON s.route_id = r.route_id
        WHERE r.origin = ? 
          AND r.destination = ?
          AND s.departure_time >= ?
          AND s.departure_time <= ?
        ORDER BY s.departure_time
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, origin);
            stmt.setString(2, destination);
            stmt.setTimestamp(3, Timestamp.valueOf(minDeparture));
            stmt.setTimestamp(4, Timestamp.valueOf(maxDeparture));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                schedules.add(extractScheduleWithRoute(rs));
            }
        }

        return schedules;
    }

    public class DataAccessException extends RuntimeException {
        public DataAccessException(String message) {
            super(message);
        }

        public DataAccessException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}