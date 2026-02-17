package org.example.client.view;

import org.example.client.presenter.IVisitatorGUI;
import org.example.client.presenter.PersonClient;
import org.example.client.presenter.VisitatorPresenter;
import org.example.serverSide.server.serverModel.ScheduleWithRoute;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class VisitatorGUI extends JFrame implements IVisitatorGUI {
    private VisitatorPresenter presenter;
    private PersonClient person;

    private JTextField txtFrom, txtTo;
    private JButton btnSearch, btnSwap;

    private JRadioButton btnToday, btnTomorrow, btnSelectDate;
    private JSpinner dateSpinner;
    private ButtonGroup dateGroup;

    private JCheckBox chkDirectOnly, chkReturnTrip;
    private JComboBox<String> comboTransportType;
    private JButton btnAdvancedToggle;
    private JPanel advancedOptionsPanel;

    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JButton btnLogin, btnRegister;

    private JPanel resultsPanel;
    private DefaultTableModel directTableModel;
    private JTable directRoutesTable;

    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color SECONDARY_COLOR = new Color(240, 240, 245);
    private final Color ACCENT_COLOR = new Color(255, 136, 0);

    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public VisitatorGUI(PersonClient person) {
        this.presenter = new VisitatorPresenter(this, person);
        this.person = person;
        person.setPresenter(presenter);
        initializeGUI();
    }

    private void initializeGUI() {
        setTitle("Route Finder - Travel Planner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);

        mainPanel.add(createSearchPanel(), BorderLayout.NORTH);
        mainPanel.add(createResultsPanel(), BorderLayout.CENTER);
        mainPanel.add(createUserPanel(), BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
        setLocationRelativeTo(null);
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setBackground(Color.WHITE);

        Border roundedBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
        searchPanel.setBorder(roundedBorder);

        // Route selection
        JPanel routePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        routePanel.setBackground(Color.WHITE);

        txtFrom = createStyledTextField("Enter departure city");
        txtTo = createStyledTextField("Enter arrival city");

        btnSwap = createIconButton("⇄", "Swap cities");
        btnSwap.setBackground(SECONDARY_COLOR);

        routePanel.add(new JLabel("From:"));
        routePanel.add(txtFrom);
        routePanel.add(btnSwap);
        routePanel.add(new JLabel("To:"));
        routePanel.add(txtTo);

        // Date selection
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        datePanel.setBackground(Color.WHITE);

        btnToday = new JRadioButton("Today");
        btnTomorrow = new JRadioButton("Tomorrow");
        btnSelectDate = new JRadioButton("Select date:");

        dateGroup = new ButtonGroup();
        dateGroup.add(btnToday);
        dateGroup.add(btnTomorrow);
        dateGroup.add(btnSelectDate);
        btnToday.setSelected(true);

        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setEnabled(false);

        btnSelectDate.addActionListener(e -> dateSpinner.setEnabled(btnSelectDate.isSelected()));

        datePanel.add(new JLabel("Date:"));
        datePanel.add(btnToday);
        datePanel.add(btnTomorrow);
        datePanel.add(btnSelectDate);
        datePanel.add(dateSpinner);

        // Search button
        btnSearch = new JButton("SEARCH FOR ROUTES");
        btnSearch.setBackground(PRIMARY_COLOR);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Arial", Font.BOLD, 14));
        btnSearch.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        btnSearch.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Advanced options
        btnAdvancedToggle = new JButton("Advanced options ▼");
        btnAdvancedToggle.setForeground(PRIMARY_COLOR);
        btnAdvancedToggle.setBackground(Color.WHITE);
        btnAdvancedToggle.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        btnAdvancedToggle.setContentAreaFilled(false);

        advancedOptionsPanel = createAdvancedOptionsPanel();
        advancedOptionsPanel.setVisible(false);

        btnAdvancedToggle.addActionListener(e -> {
            boolean isVisible = !advancedOptionsPanel.isVisible();
            advancedOptionsPanel.setVisible(isVisible);
            btnAdvancedToggle.setText(isVisible ? "Advanced options ▲" : "Advanced options ▼");
            searchPanel.revalidate();
            searchPanel.repaint();
        });

        // Add components
        searchPanel.add(routePanel);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        searchPanel.add(datePanel);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        searchPanel.add(btnSearch);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        searchPanel.add(btnAdvancedToggle);
        searchPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        searchPanel.add(advancedOptionsPanel);

        // Event listeners
        btnSearch.addActionListener(e -> {
            try {
                presenter.searchTransport();
            } catch (IOException ex) {
                displayMessage("Error: " + ex.getMessage());
            }
        });

        btnSwap.addActionListener(e -> {
            String temp = txtFrom.getText();
            txtFrom.setText(txtTo.getText());
            txtTo.setText(temp);
        });

        return searchPanel;
    }

    private JPanel createAdvancedOptionsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 15, 10));
        panel.setBackground(SECONDARY_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                        "Advanced Options",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Arial", Font.BOLD, 12),
                        PRIMARY_COLOR
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        chkDirectOnly = new JCheckBox("Direct trips only");
        chkDirectOnly.setBackground(SECONDARY_COLOR);

        chkReturnTrip = new JCheckBox("Return trip");
        chkReturnTrip.setBackground(SECONDARY_COLOR);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        typePanel.setBackground(SECONDARY_COLOR);
        typePanel.add(new JLabel("Transport type:"));
        comboTransportType = createStyledComboBox(new String[]{"All", "Train", "Bus", "Plane", "Metro", "Tram", "Ferry"});
        typePanel.add(comboTransportType);
        String transport = comboTransportType.getSelectedItem().toString();
        panel.add(chkDirectOnly);
        panel.add(chkReturnTrip);
        panel.add(typePanel);
        panel.add(new JLabel()); // Empty cell for layout

        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel resultsPanel = new JPanel(new BorderLayout());
        resultsPanel.setBackground(Color.WHITE);

        // Create single results panel
        JPanel mainPanel = createDirectRoutesPanel();

        TitledBorder titleBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECONDARY_COLOR, 1),
                "Available Routes",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                PRIMARY_COLOR
        );
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                titleBorder,
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        resultsPanel.add(mainPanel, BorderLayout.CENTER);
        return resultsPanel;
    }

    private JPanel createDirectRoutesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"Route", "Transport", "Departure", "Arrival", "Duration", "Price", "Details"};
        directTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only details column is "editable" for button
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 6 ? JButton.class : String.class;
            }
        };

        directRoutesTable = new JTable(directTableModel);
        directRoutesTable.setRowHeight(35);
        directRoutesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        directRoutesTable.getTableHeader().setBackground(PRIMARY_COLOR);
        directRoutesTable.getTableHeader().setForeground(Color.WHITE);

        // Add button renderer for details column
        directRoutesTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        directRoutesTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(directRoutesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(SECONDARY_COLOR, 1));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createUserPanel() {
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(Color.WHITE);
        userPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        btnLogin = createTextButton("Login");
        btnRegister = createTextButton("Create Account");

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnRegister);

        JLabel statusLabel = new JLabel("Search for available routes");
        statusLabel.setForeground(new Color(100, 100, 100));

        userPanel.add(statusLabel, BorderLayout.WEST);
        userPanel.add(buttonPanel, BorderLayout.EAST);

        btnLogin.addActionListener(e -> new LoginGUI(person));
        btnRegister.addActionListener(e -> presenter.showAddAccountDialog());

        return userPanel;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(15);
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

    @Override
    public String getDepartureCity() {
        return txtFrom.getText();
    }

    @Override
    public String getArrivalCity() {
        return txtTo.getText();
    }

    @Override
    public String getSelectedFilter() {
        StringBuilder filter = new StringBuilder();
        if (chkDirectOnly.isSelected()) filter.append("DirectOnly;");
        if (chkReturnTrip.isSelected()) filter.append("ReturnTrip;");
        filter.append("Type:").append(comboTransportType.getSelectedItem());
        return filter.toString();
    }

    public boolean isDirectOnly() {
        return chkDirectOnly.isSelected();
    }

    public boolean isReturnTrip() {
        return chkReturnTrip.isSelected();
    }

    public String getTransportType() {
        return (String) comboTransportType.getSelectedItem();
    }

    public String getSelectedDate() {
        if (btnToday.isSelected()) return "today";
        if (btnTomorrow.isSelected()) return "tomorrow";
        return "selected";
    }

    @Override
    public void displayMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    @Override
    public void showTransportList(List<RouteRow> directResults) {
        directTableModel.setRowCount(0);

        if (directResults.isEmpty()) {
            directTableModel.addRow(new Object[]{
                    "No routes found", "", "", "", "", "", ""
            });
            return;
        }

        for (RouteRow r : directResults) {
            directTableModel.addRow(new Object[]{
                    r.route(),
                    r.transport(),
                    r.departure(),
                    r.arrival(),
                    r.duration(),
                    r.price(),
                    "View"
            });
        }

        // Update table border to show count
        directRoutesTable.setBorder(BorderFactory.createTitledBorder(
                "Direct Routes (" + directResults.size() + ")"
        ));
    }


    private String getTransportType(int transportId) {
        // This is a simplified version - you might want to look up the actual transport type
        switch (transportId % 4) {
            case 0: return "Train";
            case 1: return "Bus";
            case 2: return "Plane";
            case 3: return "Metro";
            default: return "Transport";
        }
    }

    public LocalDateTime getSelectedDateTime() {
        // You need to implement this based on your date selection components
        if (btnToday.isSelected()) {
            return LocalDateTime.now();
        } else if (btnTomorrow.isSelected()) {
            return LocalDateTime.now().plusDays(1);
        } else if (btnSelectDate.isSelected() && dateSpinner.getValue() != null) {
            // Parse the date from spinner and add a default time (e.g., 8:00 AM)
            java.util.Date date = (java.util.Date) dateSpinner.getValue();
            return LocalDateTime.of(
                    date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate(),
                    LocalTime.of(8, 0) // Default to 8:00 AM
            );
        }
        return LocalDateTime.now();
    }

    private String calculateDuration(LocalDateTime departure, LocalDateTime arrival) {
        Duration duration = Duration.between(departure, arrival);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        return String.format("%d:%02d", hours, minutes);
    }

    public void showMessage(String s) {
        JOptionPane.showMessageDialog(this, s);
    }

    public LocalDateTime getDate() {
        if(btnSelectDate.isSelected()) {return getSelectedDateTime();}
        else if(btnToday.isSelected()) {return LocalDateTime.now();}
        else if(btnTomorrow.isSelected()) {return LocalDateTime.now().plusDays(1);}
        else return null;
    }

    // Button renderer and editor for table buttons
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
                // Handle button click - show route details
                int row = directRoutesTable.getSelectedRow();
                if (row >= 0) {
                    String route = (String) directTableModel.getValueAt(row, 0);
                    String departure = (String) directTableModel.getValueAt(row, 2);
                    String arrival = (String) directTableModel.getValueAt(row, 3);
                    String price = (String) directTableModel.getValueAt(row, 5);

                    JOptionPane.showMessageDialog(button,
                            "Route Details:\n" +
                                    "Route: " + route + "\n" +
                                    "Departure: " + departure + "\n" +
                                    "Arrival: " + arrival + "\n" +
                                    "Price: " + price,
                            "Route Information",
                            JOptionPane.INFORMATION_MESSAGE);
                }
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