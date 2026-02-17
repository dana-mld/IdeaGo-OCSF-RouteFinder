package org.example.client.view;

import com.mysql.cj.xdevapi.Client;
import org.example.client.presenter.LoginPresenter;
import org.example.client.presenter.PersonClient;


import javax.swing.*;

import org.example.client.presenter.LoginPresenter;
import org.example.client.presenter.PersonClient;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import org.example.client.presenter.LoginPresenter;
import org.example.client.presenter.PersonClient;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginGUI extends JFrame {
    private final LoginPresenter presenter;
    private final PersonClient client;

    // Components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton visitorButton; // This will now be "Enter without account"
    private JButton registerButton;

    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color SECONDARY_COLOR = new Color(240, 240, 245);
    private final Color ACCENT_COLOR = new Color(255, 136, 0);
    private final Color VISITOR_COLOR = new Color(100, 100, 120);
    private final Color ERROR_COLOR = new Color(220, 53, 69);
    private final Color SUCCESS_COLOR = new Color(40, 167, 69);

    public LoginGUI(PersonClient client) {
        this.client = client;
        this.presenter = new LoginPresenter(this, client);
        client.setPresenter(presenter);
        initializeGUI();
        setupListeners();
    }

    private void initializeGUI() {
        setTitle("Login - IdeaGo Route Finder");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 600);
        setMinimumSize(new Dimension(400, 550));
        setLocationRelativeTo(null);


        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        mainPanel.add(createFormPanel(), BorderLayout.CENTER);

        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logoLabel = new JLabel("🚆");
        logoLabel.setFont(new Font("Arial", Font.PLAIN, 48));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("IdeaGo Route Finder");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Sign in to your account");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logoLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        headerPanel.add(subtitleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        return headerPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);

        JPanel usernamePanel = createInputPanel("👤", "Username or Email");
        usernameField = (JTextField) ((JPanel) usernamePanel.getComponent(1)).getComponent(0);

        JPanel passwordPanel = createInputPanel("🔒", "Password");
        passwordField = (JPasswordField) ((JPanel) passwordPanel.getComponent(1)).getComponent(0);

        JPanel optionsPanel = new JPanel(new BorderLayout());
        optionsPanel.setBackground(Color.WHITE);
        optionsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));


        loginButton = new JButton("Sign In");
        stylePrimaryButton(loginButton);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        JPanel dividerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        dividerPanel.setBackground(Color.WHITE);
        dividerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JSeparator sepLeft = new JSeparator(SwingConstants.HORIZONTAL);
        sepLeft.setPreferredSize(new Dimension(80, 1));
        JSeparator sepRight = new JSeparator(SwingConstants.HORIZONTAL);
        sepRight.setPreferredSize(new Dimension(80, 1));

        JLabel orLabel = new JLabel("or");
        orLabel.setForeground(new Color(150, 150, 150));
        orLabel.setFont(new Font("Arial", Font.BOLD, 12));

        dividerPanel.add(sepLeft);
        dividerPanel.add(orLabel);
        dividerPanel.add(sepRight);

        formPanel.add(usernamePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(passwordPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(optionsPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(loginButton);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(dividerPanel);

        return formPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        visitorButton = new JButton("Enter without account");
        visitorButton.setBackground(Color.WHITE);
        visitorButton.setForeground(VISITOR_COLOR);
        visitorButton.setFont(new Font("Arial", Font.PLAIN, 13));
        visitorButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        visitorButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        visitorButton.setFocusPainted(false);
        visitorButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        visitorButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                visitorButton.setBackground(new Color(248, 248, 248));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                visitorButton.setBackground(Color.WHITE);
            }
        });

        JSeparator footerDivider = new JSeparator(SwingConstants.HORIZONTAL);
        footerDivider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        footerDivider.setForeground(new Color(230, 230, 230));

        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        registerPanel.setBackground(Color.WHITE);
        registerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));


        footerPanel.add(visitorButton);
        footerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        footerPanel.add(footerDivider);
        footerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        footerPanel.add(registerPanel);

        return footerPanel;
    }

    private JPanel createInputPanel(String icon, String placeholder) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        iconLabel.setPreferredSize(new Dimension(30, 30));

        JPanel fieldContainer = new JPanel(new BorderLayout());
        fieldContainer.setBackground(Color.WHITE);

        JComponent field;
        if (placeholder.equals("Password")) {
            field = new JPasswordField();
            passwordField = (JPasswordField) field;
        } else {
            field = new JTextField();
            usernameField = (JTextField) field;
        }

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 5, 8, 5)
        ));
        field.setOpaque(false);

        if (field instanceof JTextField) {
            ((JTextField) field).setText(placeholder);
            ((JTextField) field).setForeground(new Color(150, 150, 150));

            field.addFocusListener(new java.awt.event.FocusAdapter() {
                public void focusGained(java.awt.event.FocusEvent evt) {
                    if (((JTextField) field).getText().equals(placeholder)) {
                        ((JTextField) field).setText("");
                        ((JTextField) field).setForeground(Color.BLACK);
                    }
                }

                public void focusLost(java.awt.event.FocusEvent evt) {
                    if (((JTextField) field).getText().isEmpty()) {
                        ((JTextField) field).setText(placeholder);
                        ((JTextField) field).setForeground(new Color(150, 150, 150));
                    }
                }
            });
        }

        fieldContainer.add(field, BorderLayout.CENTER);

        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(fieldContainer, BorderLayout.CENTER);

        return panel;
    }

    private void stylePrimaryButton(JButton button) {
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 82, 184));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
    }

    private void setupListeners() {
        loginButton.addActionListener(e -> presenter.login());

        visitorButton.addActionListener(e -> {
            new VisitatorGUI(client);
            dispose();
        });





        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> presenter.login());
    }

    public String getUsername() {
        String text = usernameField.getText();
        return text.equals("Username or Email") ? "" : text;
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }


    public void showMessage(String msg) {
        int messageType = JOptionPane.INFORMATION_MESSAGE;
        String title = "Information";

        if (msg.toLowerCase().contains("error") || msg.toLowerCase().contains("fail")) {
            messageType = JOptionPane.ERROR_MESSAGE;
            title = "Error";
        } else if (msg.toLowerCase().contains("success") || msg.toLowerCase().contains("welcome")) {
            messageType = JOptionPane.INFORMATION_MESSAGE;
            title = "Success";
        }

        JOptionPane.showMessageDialog(this, msg, title, messageType);
    }

    public void showLoading(boolean isLoading) {
        if (isLoading) {
            loginButton.setText("Signing in...");
            loginButton.setEnabled(false);
            usernameField.setEnabled(false);
            passwordField.setEnabled(false);
            visitorButton.setEnabled(false);
        } else {
            loginButton.setText("Sign In");
            loginButton.setEnabled(true);
            usernameField.setEnabled(true);
            passwordField.setEnabled(true);
            visitorButton.setEnabled(true);
        }
    }

    public void clearFields() {
        usernameField.setText("Username or Email");
        usernameField.setForeground(new Color(150, 150, 150));
        passwordField.setText("");
    }

    public void highlightErrorField(String fieldName) {
        switch (fieldName.toLowerCase()) {
            case "username":
                usernameField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, ERROR_COLOR),
                        BorderFactory.createEmptyBorder(8, 5, 8, 5)
                ));
                usernameField.requestFocus();
                break;
            case "password":
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, ERROR_COLOR),
                        BorderFactory.createEmptyBorder(8, 5, 8, 5)
                ));
                passwordField.requestFocus();
                break;
        }
    }

    public void resetErrorHighlights() {
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 5, 8, 5)
        ));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 5, 8, 5)
        ));
    }
}