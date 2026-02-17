package org.example.serverSide.server.adapters;


import org.example.serverSide.server.serverModel.Person;
import org.example.serverSide.server.serverModel.repositories.ResultSetAdapter;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PersonAdapter implements ResultSetAdapter<Person> {

    @Override
    public Person adapt(ResultSet rs) throws SQLException {
        return new Person(
                rs.getInt("person_id"),
                rs.getString("name"),
                rs.getString("email")
        );
    }
}