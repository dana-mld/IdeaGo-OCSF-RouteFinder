package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.adapters.AccountWithPersonAdapter;
import org.example.serverSide.server.serverModel.Account;
import org.example.serverSide.server.serverModel.AccountWithPerson;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository extends Repository {

    private final AccountWithPersonAdapter adapter;

    public AccountRepository(Connection connection) {
        super(connection);
        this.adapter = new AccountWithPersonAdapter();
    }

    public AccountWithPerson findByUsername(String username) {
        String sql = """
            SELECT a.account_id, a.username, a.password_hash, a.is_active,
                   p.person_id, p.name, p.email,
                   r.name AS role_name
            FROM Account a
            JOIN Person p ON a.person_id = p.person_id
            JOIN PersonRole pr ON p.person_id = pr.person_id
            JOIN Role r ON pr.role_id = r.role_id
            WHERE a.username = ?
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return adapter.adapt(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public AccountWithPerson findById(int accountId) {
        String sql = """
            SELECT a.account_id, a.username, a.password_hash, a.is_active,
                   p.person_id, p.name, p.email,
                   r.name AS role_name
            FROM Account a
            JOIN Person p ON a.person_id = p.person_id
            JOIN PersonRole pr ON p.person_id = pr.person_id
            JOIN Role r ON pr.role_id = r.role_id
            WHERE a.account_id = ?
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return adapter.adapt(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public List<AccountWithPerson> findAll() {
        List<AccountWithPerson> list = new ArrayList<>();
        String sql = """
            SELECT a.account_id, a.username, a.password_hash, a.is_active,
                   p.person_id, p.name, p.email,
                   r.name AS role_name
            FROM Account a
            JOIN Person p ON a.person_id = p.person_id
            JOIN PersonRole pr ON p.person_id = pr.person_id
            JOIN Role r ON pr.role_id = r.role_id
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(adapter.adapt(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
    public void addAccount(Account account) {
        String sql = """
        INSERT INTO account (person_id, username, password_hash, is_active, created_at)
        VALUES (?, ?, ?, ?, ?)
    """;
Date now = Date.valueOf(LocalDate.now());
        try (PreparedStatement stmt =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, account.getPersonId());
            stmt.setString(2, account.getUsername());
            stmt.setString(3, account.getPassword());
            stmt.setBoolean(4, true);
            stmt.setDate(5, now);

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                account.setId(keys.getInt(1));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean updateAccount(AccountWithPerson acc) {
        String sql = "UPDATE Account SET username = ?, password_hash = ?, is_active = ? WHERE account_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, acc.getUsername());
            stmt.setString(2, acc.getPasswordHash());
            stmt.setBoolean(3, acc.getActive());
            stmt.setInt(4, acc.getAccountId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean deleteAccount(int accountId) {
        String sql = "DELETE FROM Account WHERE account_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
