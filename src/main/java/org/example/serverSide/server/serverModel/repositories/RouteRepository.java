package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.adapters.RouteAdapter;
import org.example.serverSide.server.serverModel.Route;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RouteRepository extends Repository {

    private final RouteAdapter routeAdapter;

    public RouteRepository(Connection connection) {
        super(connection);
        this.routeAdapter = new RouteAdapter();
    }

    public List<Route> findAll() {
        List<Route> routes = new ArrayList<>();
        String sql = "SELECT route_id, origin, destination, distance_km FROM Route ORDER BY origin, destination";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                routes.add(routeAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding all routes", e);
        }

        return routes;
    }

    public Route findById(int routeId) {
        String sql = "SELECT route_id, origin, destination, distance_km FROM Route WHERE route_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, routeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return routeAdapter.adapt(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding route by ID: " + routeId, e);
        }

        return null;
    }

    public List<Route> findByOrigin(String origin) {
        List<Route> routes = new ArrayList<>();
        String sql = "SELECT route_id, origin, destination, distance_km FROM Route WHERE origin = ? ORDER BY destination";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, origin);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                routes.add(routeAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding routes by origin: " + origin, e);
        }

        return routes;
    }

    public List<Route> findByDestination(String destination) {
        List<Route> routes = new ArrayList<>();
        String sql = "SELECT route_id, origin, destination, distance_km FROM Route WHERE destination = ? ORDER BY origin";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, destination);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                routes.add(routeAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding routes by destination: " + destination, e);
        }

        return routes;
    }

    public List<Route> findByOriginAndDestination(String origin, String destination) {
        List<Route> routes = new ArrayList<>();
        String sql = "SELECT route_id, origin, destination, distance_km FROM Route WHERE origin = ? AND destination = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, origin);
            stmt.setString(2, destination);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                routes.add(routeAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding routes by origin and destination: " + origin + " -> " + destination, e);
        }

        return routes;
    }

    public int insert(Route route) {
        String sql = "INSERT INTO Route (origin, destination, distance_km) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, route.getOrigin());
            stmt.setString(2, route.getDestination());
            stmt.setBigDecimal(3, route.getDistanceKm());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
            return -1;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error inserting route: " + route, e);
        }
    }

    public boolean update(Route route) {
        String sql = "UPDATE Route SET origin = ?, destination = ?, distance_km = ? WHERE route_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, route.getOrigin());
            stmt.setString(2, route.getDestination());
            stmt.setBigDecimal(3, route.getDistanceKm());
            stmt.setInt(4, route.getRouteId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error updating route: " + route, e);
        }
    }

    public boolean delete(int routeId) {
        String sql = "DELETE FROM Route WHERE route_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, routeId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error deleting route with ID: " + routeId, e);
        }
    }

    public boolean hasDependencies(int routeId) {
        String sql = "SELECT COUNT(*) as count FROM Schedule WHERE route_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, routeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            return false;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error checking dependencies for route ID: " + routeId, e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) as total FROM Route";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error counting routes", e);
        }
    }

    public List<Route> searchByKeyword(String keyword) {
        List<Route> routes = new ArrayList<>();
        String sql = "SELECT route_id, origin, destination, distance_km FROM Route " +
                "WHERE origin LIKE ? OR destination LIKE ? ORDER BY origin, destination";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                routes.add(routeAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error searching routes by keyword: " + keyword, e);
        }

        return routes;
    }

    public List<String> getAllOrigins() {
        List<String> origins = new ArrayList<>();
        String sql = "SELECT DISTINCT origin FROM Route ORDER BY origin";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                origins.add(rs.getString("origin"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error getting all origins", e);
        }

        return origins;
    }

    public List<String> getAllDestinations() {
        List<String> destinations = new ArrayList<>();
        String sql = "SELECT DISTINCT destination FROM Route ORDER BY destination";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                destinations.add(rs.getString("destination"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error getting all destinations", e);
        }

        return destinations;
    }

}