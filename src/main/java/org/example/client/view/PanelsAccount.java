package org.example.client.view;

import org.example.client.presenter.AdminPresenter;
import org.example.serverSide.server.serverModel.AccountWithPerson;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class PanelsAccount {
    private final AdminPresenter presenter;
    private final JFrame parentFrame; // Need this for dialogs

    public PanelsAccount(AdminPresenter presenter, JFrame parentFrame) {
        this.presenter = presenter;
        this.parentFrame = parentFrame;
    }

    public void showEditAccountDialog(int accountId) {
        if (accountId != -1) {
            // Get account from presenter, not from cache
            AccountWithPerson account = presenter.getAccountById(accountId);
            if (account != null) {
                displayEditDialog(account);
            } else {
                presenter.requestAccountData(accountId);
            }
        }
        else {
            JOptionPane.showMessageDialog(parentFrame, "Please select an account first");
            return;  // <-- IMPORTANT: Return here!

        }
    }

    private void displayEditDialog(AccountWithPerson account) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        JLabel titleLabel = new JLabel("Edit Account #" + account.getAccountId());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(0, 102, 204));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 20, 10);
        panel.add(titleLabel, gbc);

        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.gridwidth = 1;

        JTextField usernameField = createStyledTextField(account.getUsername(), "Username");
        usernameField.setEditable(false); // Username shouldn't be changed

        JPasswordField passwordField = new JPasswordField(15);
        styleTextField(passwordField);
        passwordField.setText("********");

        JButton changePasswordBtn = new JButton("Change Password");
        changePasswordBtn.setFont(new Font("Arial", Font.PLAIN, 10));
        changePasswordBtn.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        changePasswordBtn.setBackground(new Color(240, 240, 245));

        JTextField nameField = createStyledTextField(account.getName(), "Full name");
        JTextField emailField = createStyledTextField(account.getEmail(), "Email");

        JComboBox<String> roleComboBox = new JComboBox<>(new String[]{
                "USER", "CLIENT", "EMPLOYEE", "MANAGER", "ADMIN"
        });
        roleComboBox.setSelectedItem(account.getRole());
        styleComboBox(roleComboBox);

        JCheckBox activeCheckbox = new JCheckBox("Account active", account.getActive());
        activeCheckbox.setBackground(Color.WHITE);
        activeCheckbox.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel passwordChangePanel = new JPanel(new GridLayout(2, 2, 5, 5));
        passwordChangePanel.setBackground(Color.WHITE);
        passwordChangePanel.setBorder(BorderFactory.createTitledBorder("Change Password"));
        passwordChangePanel.setVisible(false);

        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        passwordChangePanel.add(new JLabel("New Password:"));
        passwordChangePanel.add(newPasswordField);
        passwordChangePanel.add(new JLabel("Confirm Password:"));
        passwordChangePanel.add(confirmPasswordField);

        int row = 1;

        addFormRow(panel, gbc, "Username:", usernameField, row++);

        JPanel passwordPanel = new JPanel(new BorderLayout(5, 0));
        passwordPanel.setBackground(Color.WHITE);
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(changePasswordBtn, BorderLayout.EAST);

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        panel.add(passwordPanel, gbc);
        row++;

        addFormRow(panel, gbc, "Full Name:", nameField, row++);

        addFormRow(panel, gbc, "Email:", emailField, row++);

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Role:"), gbc);

        gbc.gridx = 1;
        panel.add(roleComboBox, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(activeCheckbox, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(passwordChangePanel, gbc);
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        row++;

        JLabel infoLabel = new JLabel(
                "<html><small><i>Account ID: " + account.getAccountId() + "</i></small></html>"
        );
        infoLabel.setForeground(new Color(100, 100, 100));
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 5, 10);
        panel.add(infoLabel, gbc);
        gbc.insets = new Insets(5, 10, 5, 10);

        changePasswordBtn.addActionListener(e -> {
            boolean isVisible = passwordChangePanel.isVisible();
            passwordChangePanel.setVisible(!isVisible);
            changePasswordBtn.setText(isVisible ? "Change Password" : "Cancel Change");

            if (!isVisible) {
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            }
            panel.revalidate();
        });

        String[] options = {"Save Changes", "Cancel", account.getActive() ? "Deactivate" : "Activate"};
        int result = JOptionPane.showOptionDialog(
                parentFrame,
                panel,
                "Edit Account",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (result == 0) {
            saveAccountChanges(account, nameField, emailField, roleComboBox,
                    activeCheckbox, newPasswordField, confirmPasswordField);
        } else if (result == 2) {
            toggleAccountActivation(account);
        }
    }

    private void saveAccountChanges(AccountWithPerson originalAccount,
                                    JTextField nameField, JTextField emailField,
                                    JComboBox<String> roleComboBox, JCheckBox activeCheckbox,
                                    JPasswordField newPasswordField, JPasswordField confirmPasswordField) {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();
        boolean active = activeCheckbox.isSelected();
        char[] newPassword = newPasswordField.getPassword();
        char[] confirmPassword = confirmPasswordField.getPassword();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Name cannot be empty");
            return;
        }

        if (email.isEmpty() || !isValidEmail(email)) {
            JOptionPane.showMessageDialog(parentFrame, "Please enter a valid email");
            return;
        }

        boolean changingPassword = newPassword.length > 0 || confirmPassword.length > 0;
        if (changingPassword) {
            if (newPassword.length < 6) {
                JOptionPane.showMessageDialog(parentFrame, "Password must be at least 6 characters");
                return;
            }

            if (!Arrays.equals(newPassword, confirmPassword)) {
                JOptionPane.showMessageDialog(parentFrame, "Passwords do not match");
                return;
            }
        }

        // CALL PRESENTER to handle the update
        String passwordStr = changingPassword ? new String(newPassword) : null;
        String confirmPasswordStr = changingPassword ? new String(confirmPassword) : null;

        presenter.updateAccount(originalAccount, name, email, role, active,
                passwordStr, confirmPasswordStr);
    }

    private void toggleAccountActivation(AccountWithPerson account) {
        String action = account.getActive() ? "deactivate" : "activate";
        String message = account.getActive() ?
                "Deactivating will prevent the user from logging in." :
                "Activating will allow the user to log in again.";

        int confirm = JOptionPane.showConfirmDialog(
                parentFrame,
                "<html>Are you sure you want to " + action + " account:<br>" +
                        "<b>" + account.getUsername() + "</b>?<br><br>" + message + "</html>",
                "Confirm " + (account.getActive() ? "Deactivation" : "Activation"),
                JOptionPane.YES_NO_OPTION,
                account.getActive() ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            // CALL PRESENTER to handle activation/deactivation
            presenter.toggleAccountActivation(account.getAccountId());
        }
    }

    public void deleteAccount(int accountId) {
        if (accountId == -1) {
            JOptionPane.showMessageDialog(parentFrame, "Please select an account first");
            return;
        }

        AccountWithPerson account = presenter.getAccountById(accountId);
        if (account == null) {
            JOptionPane.showMessageDialog(parentFrame, "Account not found");
            return;
        }

        int option = JOptionPane.showConfirmDialog(
                parentFrame,
                "<html>Are you sure you want to <b style='color:red'>PERMANENTLY DELETE</b> account:<br>" +
                        "<b>" + account.getUsername() + "</b> (" + account.getName() + ")<br><br>" +
                        "This action cannot be undone!</html>",
                "Confirm Permanent Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (option == JOptionPane.YES_OPTION) {
            // CALL PRESENTER to handle deletion
            presenter.deleteAccount(accountId);
        }
    }

    public void onGetAccountResponseSimple(AccountWithPerson a) {
        JTextField usernameField = new JTextField(a.getUsername());
        JCheckBox activeCheckBox = new JCheckBox("Active", a.getActive());

        Object[] message = {
                "Username:", usernameField,
                "Active:", activeCheckBox
        };

        int option = JOptionPane.showConfirmDialog(parentFrame, message, "Edit Account", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            // CALL PRESENTER to handle update
            presenter.updateAccountSimple(a.getAccountId(), usernameField.getText(), activeCheckBox.isSelected());
        }
    }

    public void showAddAccountDialog() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        JLabel titleLabel = new JLabel("Create New User Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(0, 102, 204));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 20, 10);
        panel.add(titleLabel, gbc);

        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.gridwidth = 1;

        JTextField usernameField = createStyledTextField("", "Enter username");
        JPasswordField passwordField = new JPasswordField(15);
        styleTextField(passwordField);

        JTextField nameField = createStyledTextField("", "Full name");
        JTextField emailField = createStyledTextField("", "email@example.com");

        JComboBox<String> roleComboBox = new JComboBox<>(new String[]{
                "USER", "CLIENT", "EMPLOYEE", "MANAGER", "ADMIN"
        });
        roleComboBox.setBackground(Color.WHITE);
        roleComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        roleComboBox.setFont(new Font("Arial", Font.PLAIN, 12));

        JCheckBox activeCheckbox = new JCheckBox("Account active", true);
        activeCheckbox.setBackground(Color.WHITE);
        activeCheckbox.setFont(new Font("Arial", Font.PLAIN, 12));

        int row = 1;

        // Username
        addFormRow(panel, gbc, "Username:", usernameField, row++);

        // Password
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setBackground(Color.WHITE);
        passwordPanel.add(passwordField, BorderLayout.CENTER);

        JButton showPasswordBtn = new JButton("👁️");
        showPasswordBtn.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        showPasswordBtn.setBackground(new Color(240, 240, 245));
        showPasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        showPasswordBtn.setToolTipText("Show password");

        showPasswordBtn.addActionListener(e -> {
            if (passwordField.getEchoChar() == '•') {
                passwordField.setEchoChar((char) 0);
                showPasswordBtn.setText("🙈");
            } else {
                passwordField.setEchoChar('•');
                showPasswordBtn.setText("👁️");
            }
        });

        passwordPanel.add(showPasswordBtn, BorderLayout.EAST);

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        panel.add(passwordPanel, gbc);
        row++;

        // Name
        addFormRow(panel, gbc, "Full Name:", nameField, row++);

        // Email
        addFormRow(panel, gbc, "Email:", emailField, row++);

        // Role
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Role:"), gbc);

        gbc.gridx = 1;
        panel.add(roleComboBox, gbc);
        row++;

        // Active checkbox
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(activeCheckbox, gbc);
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel infoLabel = new JLabel("<html><small><i>USER role: Standard user with basic access</i></small></html>");
        infoLabel.setForeground(new Color(100, 100, 100));
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        gbc.gridx = 0;
        gbc.gridy = ++row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 5, 10);
        panel.add(infoLabel, gbc);
        gbc.insets = new Insets(5, 10, 5, 10);

        String[] options = {"Create Account", "Cancel"};
        int result = JOptionPane.showOptionDialog(
                parentFrame,
                panel,
                "Add New Account",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (result == 0) {
            StringBuilder errors = new StringBuilder();

            if (usernameField.getText().trim().isEmpty()) {
                errors.append("• Username is required\n");
            }
            if (passwordField.getPassword().length == 0) {
                errors.append("• Password is required\n");
            }
            if (nameField.getText().trim().isEmpty()) {
                errors.append("• Full name is required\n");
            }
            if (emailField.getText().trim().isEmpty() ||
                    !isValidEmail(emailField.getText().trim())) {
                errors.append("• Valid email is required\n");
            }

            if (errors.length() > 0) {
                JOptionPane.showMessageDialog(
                        parentFrame,
                        "Please fix the following errors:\n\n" + errors.toString(),
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
                showAddAccountDialog();
                return;
            }

            // Extract data and pass to PRESENTER
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String role = (String) roleComboBox.getSelectedItem();
            boolean active = activeCheckbox.isSelected();

            // CALL PRESENTER TO HANDLE THE BUSINESS LOGIC
            presenter.createAccount(username, password, name, email, role, active);
        }
    }

    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        comboBox.setFont(new Font("Arial", Font.PLAIN, 12));
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private JTextField createStyledTextField(String text, String placeholder) {
        JTextField field = new JTextField(text, 15);
        styleTextField(field);

        if (text.isEmpty() && !placeholder.isEmpty()) {
            field.setText(placeholder);
            field.setForeground(new Color(150, 150, 150));

            field.addFocusListener(new java.awt.event.FocusAdapter() {
                public void focusGained(java.awt.event.FocusEvent evt) {
                    if (field.getText().equals(placeholder)) {
                        field.setText("");
                        field.setForeground(Color.BLACK);
                    }
                }

                public void focusLost(java.awt.event.FocusEvent evt) {
                    if (field.getText().isEmpty()) {
                        field.setText(placeholder);
                        field.setForeground(new Color(150, 150, 150));
                    }
                }
            });
        }

        return field;
    }

    private void styleTextField(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setFont(new Font("Arial", Font.PLAIN, 12));
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }
}