package org.example.client.view;

import org.example.client.presenter.AdminPresenter;
import org.example.client.presenter.IAdminGUI;
import org.example.client.presenter.PersonClient;
import org.example.serverSide.server.serverModel.AccountWithPerson;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminGUI extends JFrame implements IAdminGUI {

    private final AdminPresenter presenter;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private PersonClient person;
    private final PanelsAccount panelsAccount;

    public AdminGUI(PersonClient client, JFrame parent) {
        this.presenter = new AdminPresenter(this, client);
        this.person = client;
        this.panelsAccount = new PanelsAccount(presenter, parent);
        person.setPresenter(presenter);
        setTitle("Admin - Manage Accounts");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);

        String[] columns = {"Account ID", "Username", "Name", "Email", "Active"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> panelsAccount.showAddAccountDialog());
        editButton.addActionListener(e -> panelsAccount.showEditAccountDialog(getSelectedAccountId()));
        deleteButton.addActionListener(e -> panelsAccount.deleteAccount(getSelectedAccountId()));

        setVisible(true);

        presenter.loadAccounts();
    }

    public void showAccounts(List<AccountWithPerson> accounts) {
        tableModel.setRowCount(0);
        for (AccountWithPerson a : accounts) {
            tableModel.addRow(new Object[]{
                    a.getAccountId(),
                    a.getUsername(),
                    a.getName(),
                    a.getEmail(),
                    a.getActive()
            });
        }
    }

    public int getSelectedAccountId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an account first");
            return -1;
        }
        return (int) tableModel.getValueAt(row, 0);
    }

    public void showMessage(String s) {
        JOptionPane.showMessageDialog(this, s);
    }
}
