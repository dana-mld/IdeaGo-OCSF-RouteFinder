package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.serverModel.Discount;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class DiscountRepository extends Repository {

    public DiscountRepository(Connection connection) {
        super(connection);
    }

    public List<Discount> findAll() {
        List<Discount> list = new ArrayList<>();
        String sql = "SELECT * FROM Discount ORDER BY discount_id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Discount findById(int id) {
        String sql = "SELECT * FROM Discount WHERE discount_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public int insert(Discount d) {
        String sql = "INSERT INTO Discount(discount_type, percent, conditions, active) VALUES(?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getDiscountType());
            ps.setBigDecimal(2, d.getPercent());
            ps.setString(3, d.getConditions());
            ps.setBoolean(4, d.isActive());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Discount d) {
        String sql = "UPDATE Discount SET discount_type=?, percent=?, conditions=?, active=? WHERE discount_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, d.getDiscountType());
            ps.setBigDecimal(2, d.getPercent());
            ps.setString(3, d.getConditions());
            ps.setBoolean(4, d.isActive());
            ps.setInt(5, d.getDiscountId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM Discount WHERE discount_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Discount mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("discount_id");
        String type = rs.getString("discount_type");
        BigDecimal percent = rs.getBigDecimal("percent");
        String cond = rs.getString("conditions");
        boolean active = rs.getBoolean("active");
        return new Discount(id, type, percent, cond, active);
    }
}