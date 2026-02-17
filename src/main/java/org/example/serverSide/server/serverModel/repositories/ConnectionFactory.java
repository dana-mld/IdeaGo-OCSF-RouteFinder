package org.example.serverSide.server.serverModel.repositories;



import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private static final String URL =
            "jdbc:mysql://localhost:3306/ideago";
    private static final String USER = "root";
    private static final String PASSWORD = "Enew6040";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
