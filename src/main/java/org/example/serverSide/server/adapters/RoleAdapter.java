package org.example.serverSide.server.adapters;


import org.example.serverSide.server.serverModel.Role;
import org.example.serverSide.server.serverModel.repositories.ResultSetAdapter;

import java.sql.ResultSet;
import java.sql.SQLException;

public class RoleAdapter implements ResultSetAdapter<Role> {

    @Override
    public Role adapt(ResultSet rs) throws SQLException {
        String roleName = rs.getString("name");
        return Role.valueOf(roleName);
    }
}