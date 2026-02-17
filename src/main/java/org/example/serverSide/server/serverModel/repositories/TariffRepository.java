package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.serverModel.Tariff;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TariffRepository extends Repository {

    public TariffRepository(Connection connection) {
        super(connection);
    }

    public List<Tariff> findAll() {
        List<Tariff> list = new ArrayList<>();
        String sql = "SELECT * FROM Tariff ORDER BY tariff_id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<Tariff> findByRouteId(int routeId) {
        List<Tariff> list = new ArrayList<>();
        String sql = "SELECT * FROM Tariff WHERE route_id=? ORDER BY tariff_id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, routeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Tariff findById(int tariffId) {
        String sql = "SELECT * FROM Tariff WHERE tariff_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, tariffId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public int insert(Tariff t) {
        String sql = "INSERT INTO Tariff(route_id, travel_class, base_price, valid_from, valid_to, active) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getRouteId());
            ps.setString(2, t.getTravelClass());
            ps.setBigDecimal(3, t.getBasePrice());
            if (t.getValidFrom() == null) ps.setNull(4, Types.TIMESTAMP);
            else ps.setTimestamp(4, Timestamp.valueOf(t.getValidFrom()));
            if (t.getValidTo() == null) ps.setNull(5, Types.TIMESTAMP);
            else ps.setTimestamp(5, Timestamp.valueOf(t.getValidTo()));
            ps.setBoolean(6, t.isActive());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Tariff t) {
        String sql = "UPDATE Tariff SET route_id=?, travel_class=?, base_price=?, valid_from=?, valid_to=?, active=? WHERE tariff_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, t.getRouteId());
            ps.setString(2, t.getTravelClass());
            ps.setBigDecimal(3, t.getBasePrice());
            if (t.getValidFrom() == null) ps.setNull(4, Types.TIMESTAMP);
            else ps.setTimestamp(4, Timestamp.valueOf(t.getValidFrom()));
            if (t.getValidTo() == null) ps.setNull(5, Types.TIMESTAMP);
            else ps.setTimestamp(5, Timestamp.valueOf(t.getValidTo()));
            ps.setBoolean(6, t.isActive());
            ps.setInt(7, t.getTariffId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int tariffId) {
        String sql = "DELETE FROM Tariff WHERE tariff_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, tariffId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Tariff mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("tariff_id");
        int routeId = rs.getInt("route_id");
        String travelClass = rs.getString("travel_class");
        BigDecimal basePrice = rs.getBigDecimal("base_price");

        Timestamp vf = rs.getTimestamp("valid_from");
        Timestamp vt = rs.getTimestamp("valid_to");
        LocalDateTime validFrom = (vf == null) ? null : vf.toLocalDateTime();
        LocalDateTime validTo = (vt == null) ? null : vt.toLocalDateTime();

        boolean active = rs.getBoolean("active");
        return new Tariff(id, routeId, travelClass, basePrice, validFrom, validTo, active);
    }
}