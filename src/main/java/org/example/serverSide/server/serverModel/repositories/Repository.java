package org.example.serverSide.server.serverModel.repositories;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;


public abstract class Repository {

    protected final Connection connection;

    protected Repository(Connection connection) {
        this.connection = connection;
    }
}