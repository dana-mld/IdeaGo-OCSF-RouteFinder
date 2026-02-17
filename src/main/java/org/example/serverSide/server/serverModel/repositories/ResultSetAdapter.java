package org.example.serverSide.server.serverModel.repositories;



import java.sql.ResultSet;
import java.sql.SQLException;

public interface ResultSetAdapter<T> {
    T adapt(ResultSet rs) throws SQLException;
}