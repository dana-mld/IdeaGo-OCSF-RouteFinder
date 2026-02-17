package org.example.client.view;

import org.example.client.presenter.UserPresenter;
import org.example.client.presenter.PersonClient;
import org.example.serverSide.server.serverModel.ScheduleWithRoute;
import org.example.serverSide.server.serverModel.CompositeRoute;
import org.example.serverSide.server.serverModel.SessionUser;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class UserGUI extends JFrame {
    private final UserPresenter presenter;
    private final PersonClient client;

    private JTextField txtFrom, txtTo;
    private JButton btnSearch, btnSwap, btnFilter;
    private JRadioButton btnToday, btnTomorrow, btnSelectDate;
    private JSpinner dateSpinner;

    private JButton btnReserve, btnHistory, btnLogout;
    private JLabel lblWelcome;

    private JTable routesTable, historyTable, reservationsTable;
    private DefaultTableModel routesModel, historyModel, reservationsModel;
    private JTabbedPane tabbedPane;

    // NEW: Composite routes components
    private JTabbedPane routesResultsTabbedPane;
    private JPanel directRoutesPanel;

    private DefaultTableModel directRoutesModel;
    private JTable directRoutesTable;

    private JCheckBox chkDirectOnly;
    private JComboBox<String> comboTransportType;
    private JPanel advancedOptionsPanel;
    private JButton btnAdvancedToggle;

    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color SECONDARY_COLOR = new Color(240, 240, 245);
    private final Color ACCENT_COLOR = new Color(255, 136, 0);
    private final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private final Color COMPOSITE_ROUTE_COLOR = new Color(102, 51, 153);

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM HH:mm");
public  SessionUser user;
    public UserGUI(PersonClient client, SessionUser user) {
        this.client = client;
        this.user = user;
        this.presenter = new UserPresenter(this, client, user);
        client.setPresenter(presenter);
        initializeGUI();
    }

    private void initializeGUI() {
        setTitle("User Dashboard - Route Finder");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        mainPanel.add(createUserHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createSearchPanel(), BorderLayout.WEST);
        mainPanel.add(createMainContentPanel(), BorderLayout.CENTER);
        mainPanel.add(createActionPanel(), BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createUserHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, SECONDARY_COLOR),
                new EmptyBorder(10, 5, 10, 5)
        ));

        lblWelcome = new JLabel("Welcome !");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 16));
        lblWelcome.setForeground(PRIMARY_COLOR);

        JPanel userActionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userActionsPanel.setBackground(Color.WHITE);

        btnHistory = createTextButton("Reservation History");
        btnLogout = createTextButton("Logout");

        userActionsPanel.add(btnHistory);
        userActionsPanel.add(btnLogout);

        headerPanel.add(lblWelcome, BorderLayout.WEST);
        headerPanel.add(userActionsPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(SECONDARY_COLOR, 1),
                        "Search Routes",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Arial", Font.BOLD, 13),
                        PRIMARY_COLOR
                ),
                new EmptyBorder(15, 15, 15, 15)
        ));
        searchPanel.setPreferredSize(new Dimension(320, 0));

        // Route selection
        JPanel routePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        routePanel.setBackground(Color.WHITE);

        txtFrom = createStyledTextField("From city");
        txtTo = createStyledTextField("To city");
        btnSwap = createIconButton("⇄", "Swap cities");

        routePanel.add(new JLabel("From:"));
        routePanel.add(txtFrom);
        routePanel.add(btnSwap);
        routePanel.add(new JLabel("To:"));
        routePanel.add(txtTo);

        // Date selection
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        datePanel.setBackground(Color.WHITE);

        btnToday = new JRadioButton("Today");
        btnTomorrow = new JRadioButton("Tomorrow");
        btnSelectDate = new JRadioButton("Select:");

        ButtonGroup dateGroup = new ButtonGroup();
        dateGroup.add(btnToday);
        dateGroup.add(btnTomorrow);
        dateGroup.add(btnSelectDate);
        btnToday.setSelected(true);

        dateSpinner = new JSpinner(new javax.swing.SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setEnabled(false);

        btnSelectDate.addActionListener(e -> dateSpinner.setEnabled(btnSelectDate.isSelected()));

        datePanel.add(new JLabel("Date:"));
        datePanel.add(btnToday);
        datePanel.add(btnTomorrow);
        datePanel.add(btnSelectDate);
        datePanel.add(dateSpinner);

        // Passengers and class




        // Advanced options toggle
        btnAdvancedToggle = new JButton("Advanced options ▼");
        btnAdvancedToggle.setForeground(PRIMARY_COLOR);
        btnAdvancedToggle.setBackground(Color.WHITE);
        btnAdvancedToggle.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        btnAdvancedToggle.setContentAreaFilled(false);
        btnAdvancedToggle.setAlignmentX(Component.LEFT_ALIGNMENT);

        advancedOptionsPanel = createAdvancedOptionsPanel();
        advancedOptionsPanel.setVisible(false);

        btnAdvancedToggle.addActionListener(e -> {
            boolean isVisible = !advancedOptionsPanel.isVisible();
            advancedOptionsPanel.setVisible(isVisible);
            btnAdvancedToggle.setText(isVisible ? "Advanced options ▲" : "Advanced options ▼");
            searchPanel.revalidate();
        });

        // Search and Reserve buttons
        btnSearch = new JButton("SEARCH ROUTES");
        btnSearch.setBackground(PRIMARY_COLOR);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Arial", Font.BOLD, 12));
        btnSearch.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnSearch.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnReserve = new JButton("RESERVE SELECTED");
        btnReserve.setBackground(SUCCESS_COLOR);
        btnReserve.setForeground(Color.WHITE);
        btnReserve.setFont(new Font("Arial", Font.BOLD, 12));
        btnReserve.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnReserve.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReserve.setEnabled(false);

        // Add components
        searchPanel.add(routePanel);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        searchPanel.add(datePanel);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        searchPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        searchPanel.add(btnAdvancedToggle);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        searchPanel.add(advancedOptionsPanel);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        searchPanel.add(btnSearch);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        searchPanel.add(btnReserve);
        searchPanel.add(Box.createVerticalGlue());

        // Event listeners
        btnSearch.addActionListener(e -> presenter.searchRoutes(txtFrom.getText(), txtTo.getText()));
        btnSwap.addActionListener(e -> swapCities());
        btnReserve.addActionListener(e -> reserveSelectedRoute());

        return searchPanel;
    }

    private JPanel createAdvancedOptionsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBackground(SECONDARY_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        chkDirectOnly = new JCheckBox("Direct trips only");
        chkDirectOnly.setBackground(SECONDARY_COLOR);




        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        typePanel.setBackground(SECONDARY_COLOR);
        typePanel.add(new JLabel("Type:"));
        comboTransportType = createStyledComboBox(new String[]{"All", "Train", "Bus", "Metro"});
        typePanel.add(comboTransportType);



        panel.add(typePanel);


        return panel;
    }

    private JPanel createMainContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        // Updated Routes Panel with tabs for direct/composite routes
        JPanel routesPanel = createRoutesPanel();
        tabbedPane.addTab("Available Routes", routesPanel);



        JPanel historyPanel = createHistoryPanel();
        tabbedPane.addTab("Reservation History", historyPanel);

        contentPanel.add(tabbedPane, BorderLayout.CENTER);

        return contentPanel;
    }

    private JPanel createRoutesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Create tabbed pane for direct and composite routes
        routesResultsTabbedPane = new JTabbedPane(JTabbedPane.TOP);
        routesResultsTabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        // Direct routes tab
        directRoutesPanel = createDirectRoutesPanel();
        routesResultsTabbedPane.addTab("Direct Routes", directRoutesPanel);



        TitledBorder titleBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR, 1),
                "Available Routes",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                PRIMARY_COLOR
        );

        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setBorder(BorderFactory.createCompoundBorder(
                titleBorder,
                new EmptyBorder(10, 10, 10, 10)
        ));
        containerPanel.add(routesResultsTabbedPane, BorderLayout.CENTER);

        panel.add(containerPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDirectRoutesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"Select", "Route", "Transport", "Departure", "Arrival", "Duration", "Price", "Seats"};
        directRoutesModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Only checkbox column is editable
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }
        };

        directRoutesTable = new JTable(directRoutesModel);
        directRoutesTable.setRowHeight(35);
        directRoutesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        directRoutesTable.getTableHeader().setBackground(PRIMARY_COLOR);
        directRoutesTable.getTableHeader().setForeground(Color.WHITE);

        // Handle selection for reservation
        directRoutesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = directRoutesTable.getSelectedRow() >= 0;
                btnReserve.setEnabled(hasSelection);
            }
        });

        JScrollPane scrollPane = new JScrollPane(directRoutesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(SECONDARY_COLOR, 1));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }




    private JPanel createReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"Reservation ID", "Route", "Date", "Passengers", "Class", "Status", "Price", "Actions"};
        reservationsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };

        reservationsTable = new JTable(reservationsModel);
        reservationsTable.setRowHeight(35);

        JScrollPane scrollPane = new JScrollPane(reservationsTable);

        JButton btnRefreshReservations = new JButton("Refresh Reservations");
        btnRefreshReservations.addActionListener(e -> presenter.showReservationHistory(user));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnRefreshReservations);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"History ID", "Route", "Date", "Passengers", "Class", "Status", "Price", "Travel Date"};
        historyModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyModel);
        historyTable.setRowHeight(35);

        JScrollPane scrollPane = new JScrollPane(historyTable);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsPanel.setBackground(SECONDARY_COLOR);
        statsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel statsLabel = new JLabel("Total trips: 0 | Total spent: €0.00");
        statsPanel.add(statsLabel);

        JButton btnRefreshHistory = new JButton("Refresh History");
        btnRefreshHistory.addActionListener(e -> presenter.showReservationHistory(user));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnRefreshHistory);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, SECONDARY_COLOR));


        btnHistory.addActionListener(e -> presenter.showReservationHistory(user));
        btnLogout.addActionListener(e -> {
            dispose();
            showMessage("Logged out successfully");
        });

        return actionPanel;
    }

    // Helper methods
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(12);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR, 1),
                BorderFactory.createEmptyBorder(3, 5, 3, 5)
        ));
        return combo;
    }

    private JButton createIconButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(40, 25));
        return button;
    }

    private JButton createTextButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(PRIMARY_COLOR);
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(240, 245, 255));
                button.setContentAreaFilled(true);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
                button.setContentAreaFilled(false);
            }
        });

        return button;
    }

    // Event handlers
    private void swapCities() {
        String temp = txtFrom.getText();
        txtFrom.setText(txtTo.getText());
        txtTo.setText(temp);
    }

    private void reserveSelectedRoute() {
        int selectedRow = directRoutesTable.getSelectedRow();
        if (selectedRow >= 0) {
            int scheduleId = getSelectedScheduleIdFromTable();
            if (scheduleId != -1) {
                presenter.reserveSelected(scheduleId);
            }
        } else {
            showMessage("Please select a direct route to reserve.");
        }
    }



    public void showTransportList(List<RouteRow> directResults) {
        directRoutesModel.setRowCount(0);

        for (RouteRow r : directResults) {
            directRoutesModel.addRow(new Object[]{
                    r.selected(),
                    r.route(),
                    r.transport(),
                    r.departure(),
                    r.arrival(),
                    r.duration(),
                    r.price(),
                    r.seatsAvailable()
            });
        }

        routesResultsTabbedPane.setTitleAt(0, "Direct Routes (" + directResults.size() + ")");

        if (directResults.isEmpty()) {
            directRoutesModel.addRow(new Object[]{
                    false, "No direct routes found", "", "", "", "", "", ""
            });
        }
    }

    public void showHistory(List<String[]> history) {
        historyModel.setRowCount(0);

        for (String[] record : history) {
            historyModel.addRow(record);
        }

        double totalSpent = 0.0;
        for (String[] record : history) {
            if (record.length > 6) {
                try {
                    String priceStr = record[6].replace("€", "").trim();
                    totalSpent += Double.parseDouble(priceStr);
                } catch (NumberFormatException e) {
                }
            }
        }

        showMessage(String.format("Loaded %d history entries. Total spent: €%.2f",
                history.size(), totalSpent));
    }

    public int getSelectedScheduleIdFromTable() {
        int row = directRoutesTable.getSelectedRow();
        if (row == -1) {
            showMessage("Please select a route first");
            return -1;
        }

        // Parse schedule ID from route string (assuming format: "Origin → Destination")
        String routeCell = (String) directRoutesModel.getValueAt(row, 1);
        try {
            // In a real implementation, you'd store the schedule ID in a hidden column
            // For now, return a dummy ID based on row
            return row + 1;
        } catch (Exception e) {
            return -1;
        }
    }

    public String getSelectedDate() {
        if (btnToday.isSelected()) return "today";
        if (btnTomorrow.isSelected()) return "tomorrow";
        return "selected";
    }

    public int getPassengerCount() {
        return 1;
    }



    public String getSelectedFilter() {
        StringBuilder filter = new StringBuilder();
        if (chkDirectOnly.isSelected()) filter.append("DirectOnly;");
        filter.append("Type:").append(comboTransportType.getSelectedItem());
        return filter.toString();
    }

    public boolean isDirectOnly() {
        return chkDirectOnly.isSelected();
    }

    public boolean showMultiLeg() {
        return false;
    }

    public LocalDateTime getSelectedDateTime() {
        if (btnToday.isSelected()) {
            return LocalDateTime.now();
        } else if (btnTomorrow.isSelected()) {
            return LocalDateTime.now().plusDays(1);
        } else if (btnSelectDate.isSelected() && dateSpinner.getValue() != null) {
            java.util.Date date = (java.util.Date) dateSpinner.getValue();
            if (date != null) {
                return LocalDateTime.of(
                        date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate(),
                        LocalTime.of(8, 0)
                );
            }
        }
        return LocalDateTime.now();
    }

    public String getDepartureCity() {
        return txtFrom.getText();
    }

    public String getArrivalCity() {
        return txtTo.getText();
    }

    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    public void displayMessage(String msg) {
        showMessage(msg);
    }

    public void updateWelcomeMessage(String name) {
        lblWelcome.setText("Welcome, " + name + "!");
    }

    // Helper methods
    private String getTransportType(int transportId) {
        switch (transportId % 4) {
            case 0: return "Train";
            case 1: return "Bus";
            case 2: return "Metro";
            default: return "Transport";
        }
    }

    private String calculateDuration(LocalDateTime departure, LocalDateTime arrival) {
        Duration duration = Duration.between(departure, arrival);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        return String.format("%d:%02d", hours, minutes);
    }

    private String formatDuration(long minutes) {
        long hours = minutes / 60;
        long mins = minutes % 60;
        return String.format("%d:%02d", hours, mins);
    }

    // Custom renderer classes
    class JourneyRenderer extends JTextArea implements TableCellRenderer {
        public JourneyRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {

            setText(value != null ? value.toString() : "");

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 250));
                setForeground(Color.BLACK);
            }

            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, COMPOSITE_ROUTE_COLOR.brighter()),
                    BorderFactory.createEmptyBorder(2, 5, 2, 5)
            ));

            return this;
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value != null ? value.toString() : "");
            setBackground(PRIMARY_COLOR);
            setForeground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            button.setBackground(ACCENT_COLOR);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                JOptionPane.showMessageDialog(button, "Button clicked!");
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}