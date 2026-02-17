package org.example.client.view;

import org.example.client.presenter.EmployeePresenter;
import org.example.client.presenter.IEmployeeGUI;
import org.example.client.presenter.PersonClient;
import org.example.serverSide.server.serverModel.Reservation;
import org.example.serverSide.server.serverModel.Schedule;
import org.example.serverSide.server.serverModel.Route;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class EmployeeGUI extends JFrame implements IEmployeeGUI {

    private final EmployeePresenter presenter;
    private final PersonClient person;

    // ---- ROUTES
    private final DefaultTableModel routesModel;
    private final JTable routesTable;

    // ---- SCHEDULES / CURSE
    private final DefaultTableModel schedulesModel;
    private final JTable schedulesTable;



    // ---- RESERVATIONS (GESTIONARE REZERVARI)
    private final DefaultTableModel reservationsModel;
    private final JTable reservationsTable;

    public EmployeeGUI(PersonClient client) {
        this.person = client;
        this.presenter = new EmployeePresenter(this, client);
        this.person.setPresenter(presenter);

        setTitle("Employee - Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);

        // init models + tables
        routesModel = new DefaultTableModel(new String[]{"Route ID", "From", "To", "Distance"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        routesTable = new JTable(routesModel);

        schedulesModel = new DefaultTableModel(new String[]{
                "Schedule ID", "Route ID", "Transport ID", "Departure", "Arrival", "Price"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        schedulesTable = new JTable(schedulesModel);


        reservationsModel = new DefaultTableModel(
                new String[]{"Reservation ID", "Client ID", "Schedule ID", "Seat", "Status", "CreatedAt"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        reservationsTable = new JTable(reservationsModel);

        // layout
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Routes", buildRoutesPanel());
        tabs.add("Schedules", buildSchedulesPanel());
        tabs.add("Reservations", buildReservationsPanel());

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);

        setVisible(true);

        // load initial data
        presenter.loadRoutes();
        presenter.loadSchedules();
        presenter.loadDiscounts();
    }


    private JPanel buildRoutesPanel() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton delBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(delBtn);
        buttons.add(refreshBtn);

        addBtn.addActionListener(e -> presenter.addRouteDialog());
        editBtn.addActionListener(e -> presenter.editRouteDialog(getSelectedRouteId()));
        delBtn.addActionListener(e -> presenter.deleteRoute(getSelectedRouteId()));
        refreshBtn.addActionListener(e -> presenter.loadRoutes());

        p.add(buttons, BorderLayout.NORTH);
        p.add(new JScrollPane(routesTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildSchedulesPanel() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton delBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(delBtn);
        buttons.add(refreshBtn);

        addBtn.addActionListener(e -> presenter.addScheduleDialog());
        editBtn.addActionListener(e -> presenter.editScheduleDialog(getSelectedScheduleId()));
        delBtn.addActionListener(e -> presenter.deleteSchedule(getSelectedScheduleId()));
        refreshBtn.addActionListener(e -> presenter.loadSchedules());

        p.add(buttons, BorderLayout.NORTH);
        p.add(new JScrollPane(schedulesTable), BorderLayout.CENTER);
        return p;
    }


    private JPanel buildReservationsPanel() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton viewByClientBtn = new JButton("View by client");

        buttons.add(viewByClientBtn);

        viewByClientBtn.addActionListener(e -> presenter.loadReservationsByClientDialog());

        p.add(buttons, BorderLayout.NORTH);
        p.add(new JScrollPane(reservationsTable), BorderLayout.CENTER);
        return p;
    }

    // IEmployeeGUI

    @Override
    public void showRoutes(List<Route> routes) {
        routesModel.setRowCount(0);
        for (Route route : routes) {
            routesModel.addRow(new Object[]{
                    route.getRouteId(),
                    route.getOrigin(),
                    route.getDestination(),
                    route.getDistanceKm()
            });
        }
    }

    @Override
    public void showSchedules(List<Schedule> schedules) {
        schedulesModel.setRowCount(0);
        for (Schedule schedule : schedules) {
            schedulesModel.addRow(new Object[]{  // Changed from routesModel to schedulesModel
                    schedule.getScheduleId(),
                    schedule.getRouteId(),
                    schedule.getTransportId(),
                    schedule.getDepartureTime(),
                    schedule.getArrivalTime(),
                    schedule.getPrice()
            });
        }
    }

    @Override
    public void showFares(List<?> fares) {

    }

    @Override
    public void showDiscounts(List<?> discounts) {

    }


    @Override
    public void showReservations(List<Reservation> reservations) {
        reservationsModel.setRowCount(0);

        for (Reservation reservation : reservations) {
            reservationsModel.addRow(new Object[]{
                    reservation.getReservationId(),
                    reservation.getAccountId(),
                    reservation.getScheduleId(),
                    reservation.getSeats(),
                    reservation.getStatus(),
                    reservation.getReservedAt()
            });
        }

        if (reservations.isEmpty()) {
            showMessage("No reservations found.");
        }
    }
    @Override
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    @Override
    public int getSelectedRouteId() {
        return getSelectedIdFromTable(routesTable, routesModel, 0);
    }

    @Override
    public int getSelectedScheduleId() {
        return getSelectedIdFromTable(schedulesTable, schedulesModel, 0);
    }

    @Override
    public int getSelectedFareId() {
        return 0;
    }

    @Override
    public int getSelectedDiscountId() {
        return 0;
    }


    @Override
    public void openEditDialog(String entityType, Map<String, Object> data) {
        JOptionPane.showMessageDialog(this,
                "Edit dialog for: " + entityType + "\nData: " + data,
                "Edit",
                JOptionPane.INFORMATION_MESSAGE);
    }


    private int getSelectedIdFromTable(JTable table, DefaultTableModel model, int colIndex) {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMessage("Select a row first.");
            return -1;
        }
        Object val = model.getValueAt(row, colIndex);
        if (val == null) return -1;
        try {
            return Integer.parseInt(String.valueOf(val));
        } catch (Exception e) {
            return -1;
        }
    }
}