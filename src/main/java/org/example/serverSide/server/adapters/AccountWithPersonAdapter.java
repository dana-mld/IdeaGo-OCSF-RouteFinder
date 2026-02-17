package org.example.serverSide.server.adapters;


import org.example.serverSide.server.serverModel.AccountWithPerson;
import org.example.serverSide.server.serverModel.repositories.ResultSetAdapter;

import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountWithPersonAdapter implements ResultSetAdapter<AccountWithPerson> {

    @Override
    public AccountWithPerson adapt(ResultSet rs) throws SQLException {
        return new AccountWithPerson(
                rs.getInt("account_id"),
                rs.getInt("person_id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getBoolean("is_active"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("role_name")
        );
    }
}