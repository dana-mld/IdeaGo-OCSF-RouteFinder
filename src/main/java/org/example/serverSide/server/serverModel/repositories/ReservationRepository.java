package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.adapters.ReservationAdapter;
import org.example.serverSide.server.serverModel.Reservation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationRepository extends Repository {

    private final ReservationAdapter reservationAdapter;

    public ReservationRepository(Connection connection) {
        super(connection);
        this.reservationAdapter = new ReservationAdapter();
    }

    public boolean addReservation(Reservation r) {
        String sql = "INSERT INTO Reservation (account_id, schedule_id, seats) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, r.getAccountId());
            stmt.setInt(2, r.getScheduleId());
            stmt.setInt(3, r.getSeats());
            int affected = stmt.executeUpdate();
            if (affected == 0) return false;

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) r.setReservationId(keys.getInt(1));
            return true;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Reservation> findByAccountId(int accountId) {
        String sql = "SELECT * FROM Reservation WHERE account_id = ? ORDER BY reserved_at DESC";
        List<Reservation> reservations = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                reservations.add(reservationAdapter.adapt(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return reservations;
    }

    public boolean deleteReservation(int reservationId) {
        String sql = "DELETE FROM Reservation WHERE reservation_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, reservationId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Reservation> findByScheduleId(int scheduleId) {
        String sql = "SELECT * FROM Reservation WHERE schedule_id = ?";
        List<Reservation> reservations = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, scheduleId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                reservations.add(reservationAdapter.adapt(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return reservations;
    }

    public List<Reservation> findAll() {
        String sql = "SELECT * FROM Reservation";
        List<Reservation> reservations = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                reservations.add(reservationAdapter.adapt(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return reservations;
    }

    public Reservation findById(int reservationId) {
        String sql = "SELECT * FROM Reservation WHERE reservation_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return reservationAdapter.adapt(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}