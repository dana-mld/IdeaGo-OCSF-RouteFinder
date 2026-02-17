package org.example.client.view;

import org.example.serverSide.server.serverModel.Route;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class RouteTableAdapter extends AbstractTableModel {
    private final List<Route> routes;
    private final String[] columns = {"Route ID", "From", "To", "Distance"};

    public RouteTableAdapter(List<Route> routes) {
        this.routes = routes;
    }

    @Override
    public int getRowCount() {
        return routes.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Route r = routes.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> r.getRouteId();
            case 1 -> r.getOrigin();
            case 2 -> r.getDestination();
            case 3 -> r.getDistanceKm();
            default -> null;
        };
    }

    public Route getRouteAt(int rowIndex) {
        return routes.get(rowIndex);
    }
}
