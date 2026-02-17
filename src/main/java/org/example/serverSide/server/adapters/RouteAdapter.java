package org.example.serverSide.server.adapters;


import org.example.serverSide.server.serverModel.Route;
import org.example.serverSide.server.serverModel.repositories.ResultSetAdapter;

import java.sql.ResultSet;
import java.sql.SQLException;

public class RouteAdapter implements ResultSetAdapter<Route> {

    @Override
    public Route adapt(ResultSet rs) throws SQLException {
        Route route = new Route();
        route.setRouteId(rs.getInt("route_id"));
        route.setOrigin(rs.getString("origin"));
        route.setDestination(rs.getString("destination"));
        route.setDistanceKm(rs.getBigDecimal("distance_km"));
        return route;
    }


}