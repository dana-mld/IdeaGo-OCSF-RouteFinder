package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.adapters.RoleAdapter;
import org.example.serverSide.server.serverModel.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class RoleRepository extends Repository {

    private final RoleAdapter roleAdapter;

    public RoleRepository(Connection connection) {
        super(connection);
        this.roleAdapter = new RoleAdapter();
    }

    public Role findRoleByPersonId(int personId) {
        String sql = """
            SELECT r.name
            FROM Role r
            JOIN PersonRole pr ON r.role_id = pr.role_id
            WHERE pr.person_id = ?
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return roleAdapter.adapt(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public Set<Role> findAllRolesByPersonId(int personId) {
        String sql = """
            SELECT r.name
            FROM Role r
            JOIN PersonRole pr ON r.role_id = pr.role_id
            WHERE pr.person_id = ?
        """;

        Set<Role> roles = new HashSet<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                roles.add(roleAdapter.adapt(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return roles;
    }

    public boolean setRoleForPerson(int personId, Role role) {
        try {
            connection.setAutoCommit(false);

            String deleteSql = "DELETE FROM PersonRole WHERE person_id = ?";
            try (PreparedStatement delStmt = connection.prepareStatement(deleteSql)) {
                delStmt.setInt(1, personId);
                delStmt.executeUpdate();
            }

            String insertSql = """
                INSERT INTO PersonRole (person_id, role_id)
                VALUES (?, (SELECT role_id FROM Role WHERE name = ?))
            """;
            try (PreparedStatement insStmt = connection.prepareStatement(insertSql)) {
                insStmt.setInt(1, personId);
                insStmt.setString(2, role.name());
                insStmt.executeUpdate();
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException(e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    public boolean addRoleToPerson(int personId, Role role) {
        if (findRoleByPersonId(personId) != null) {
            return false;
        }

        String sql = """
        INSERT INTO PersonRole (person_id, role_id)
        VALUES (?, (SELECT role_id FROM Role WHERE name = ?))
    """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, personId);
            stmt.setString(2, role.name());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Role findByName(String roleName) {
        String sql = "SELECT name FROM Role WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, roleName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return roleAdapter.adapt(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}