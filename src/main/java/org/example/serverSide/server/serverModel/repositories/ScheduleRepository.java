package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.adapters.ScheduleAdapter;
import org.example.serverSide.server.serverModel.Schedule;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class ScheduleRepository extends Repository {

    private final ScheduleAdapter scheduleAdapter;

    public ScheduleRepository(Connection connection) {
        super(connection);
        this.scheduleAdapter = new ScheduleAdapter();
    }

    public List<Schedule> findAll() {
        List<Schedule> schedules = new ArrayList<>();
        String sql = "SELECT schedule_id, route_id, transport_id, departure_time, arrival_time, price " +
                "FROM Schedule ORDER BY departure_time";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                schedules.add(scheduleAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding all schedules", e);
        }

        return schedules;
    }

    public Schedule findById(int scheduleId) {
        String sql = "SELECT schedule_id, route_id, transport_id, departure_time, arrival_time, price " +
                "FROM Schedule WHERE schedule_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, scheduleId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return scheduleAdapter.adapt(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding schedule by ID: " + scheduleId, e);
        }

        return null;
    }

    public List<Schedule> findByRouteId(int routeId) {
        List<Schedule> schedules = new ArrayList<>();
        String sql = "SELECT schedule_id, route_id, transport_id, departure_time, arrival_time, price " +
                "FROM Schedule WHERE route_id = ? ORDER BY departure_time";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, routeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                schedules.add(scheduleAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding schedules by route ID: " + routeId, e);
        }

        return schedules;
    }

    public List<Schedule> findByTransportId(int transportId) {
        List<Schedule> schedules = new ArrayList<>();
        String sql = "SELECT schedule_id, route_id, transport_id, departure_time, arrival_time, price " +
                "FROM Schedule WHERE transport_id = ? ORDER BY departure_time";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, transportId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                schedules.add(scheduleAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding schedules by transport ID: " + transportId, e);
        }

        return schedules;
    }

    public List<Schedule> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<Schedule> schedules = new ArrayList<>();
        String sql = "SELECT schedule_id, route_id, transport_id, departure_time, arrival_time, price " +
                "FROM Schedule WHERE departure_time BETWEEN ? AND ? ORDER BY departure_time";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                schedules.add(scheduleAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding schedules by date range", e);
        }

        return schedules;
    }

    public List<Schedule> findUpcoming() {
        List<Schedule> schedules = new ArrayList<>();
        String sql = "SELECT schedule_id, route_id, transport_id, departure_time, arrival_time, price " +
                "FROM Schedule WHERE departure_time > ? ORDER BY departure_time";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                schedules.add(scheduleAdapter.adapt(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding upcoming schedules", e);
        }

        return schedules;
    }

    public int insert(Schedule schedule) {
        String sql = "INSERT INTO Schedule (route_id, transport_id, departure_time, arrival_time, price) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, schedule.getRouteId());
            stmt.setInt(2, schedule.getTransportId());
            stmt.setTimestamp(3, Timestamp.valueOf(schedule.getDepartureTime()));
            stmt.setTimestamp(4, Timestamp.valueOf(schedule.getArrivalTime()));
            stmt.setBigDecimal(5, schedule.getPrice());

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
            throw new RuntimeException("Error inserting schedule: " + schedule, e);
        }
    }

    public boolean update(Schedule schedule) {
        String sql = "UPDATE Schedule SET route_id = ?, transport_id = ?, departure_time = ?, " +
                "arrival_time = ?, price = ? WHERE schedule_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, schedule.getRouteId());
            stmt.setInt(2, schedule.getTransportId());
            stmt.setTimestamp(3, Timestamp.valueOf(schedule.getDepartureTime()));
            stmt.setTimestamp(4, Timestamp.valueOf(schedule.getArrivalTime()));
            stmt.setBigDecimal(5, schedule.getPrice());
            stmt.setInt(6, schedule.getScheduleId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error updating schedule: " + schedule, e);
        }
    }

    public boolean delete(int scheduleId) {
        if (hasDependencies(scheduleId)) {
            throw new RuntimeException("Cannot delete schedule: it has associated reservations");
        }

        String sql = "DELETE FROM Schedule WHERE schedule_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, scheduleId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error deleting schedule with ID: " + scheduleId, e);
        }
    }

    public boolean hasDependencies(int scheduleId) {
        String sql = "SELECT COUNT(*) as count FROM Reservation WHERE schedule_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, scheduleId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
            return false;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error checking dependencies for schedule ID: " + scheduleId, e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) as total FROM Schedule";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error counting schedules", e);
        }
    }

    public boolean existsById(int scheduleId) {
        String sql = "SELECT 1 FROM Schedule WHERE schedule_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, scheduleId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error checking if schedule exists: " + scheduleId, e);
        }
    }


    public String findPriceById(int scheduleId) {
        String sql = "SELECT price FROM Schedule WHERE schedule_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, scheduleId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return String.valueOf(rs.getInt("price"));
                } else {
                    return "Schedule not found";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding price by schedule ID", e);
        }
    }

    public String findDate(int scheduleId) {
        String sql = "SELECT departure_time FROM Schedule WHERE schedule_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, scheduleId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("departure_time");
                } else {
                    return "Schedule not found";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error finding date by schedule ID", e);
        }
    }
}