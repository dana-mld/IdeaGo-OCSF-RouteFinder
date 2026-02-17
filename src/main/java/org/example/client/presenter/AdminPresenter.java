package org.example.client.presenter;

import org.example.serverSide.server.serverModel.*;

import java.io.IOException;
import java.util.*;
import java.util.List;

public class AdminPresenter extends Presenter {
    private final IAdminGUI view;
    private Map<Integer, AccountWithPerson> accountCache = new HashMap<>();

    public AdminPresenter(IAdminGUI view, PersonClient client) {
        super(client);
        this.view = view;
    }


    public void createAccount(String username, String password, String name,
                              String email, String role, boolean active) {
        try {
            String hashedPassword = Arrays.toString(password.toCharArray());

            AccountWithPerson newAcc = new AccountWithPerson(
                    0,
                    0,
                    username,
                    hashedPassword,
                    active,
                    name,
                    email,
                    role
            );

            super.personClient.sendToServer(new ClientRequest("ADD_ACCOUNT", newAcc));

            view.showMessage("Account created successfully!\n\n" +
                    "Username: " + username + "\n" +
                    "Role: " + role + "\n" +
                    "Status: " + (active ? "Active" : "Inactive"));

        } catch (Exception e) {
            view.showMessage("Error creating account: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateAccount(AccountWithPerson originalAccount, String name,
                              String email, String role, boolean active,
                              String newPassword, String confirmPassword) {
        try {
            boolean changingPassword = newPassword != null && !newPassword.isEmpty();

            AccountWithPerson updatedAccount = new AccountWithPerson(
                    originalAccount.getAccountId(),
                    originalAccount.getPersonId(),
                    originalAccount.getUsername(),
                    changingPassword ? Arrays.toString(newPassword.toCharArray()) : originalAccount.getPasswordHash(),
                    active,
                    name,
                    email,
                    role
            );

            super.personClient.sendToServer(new ClientRequest("UPDATE_ACCOUNT", updatedAccount));
            accountCache.put(updatedAccount.getAccountId(), updatedAccount);

            view.showMessage("Account updated successfully!");

        } catch (Exception e) {
            view.showMessage("Error updating account: " + e.getMessage());
        }
    }

    public void toggleAccountActivation(int accountId) {
        AccountWithPerson account = accountCache.get(accountId);
        if (account == null) {
            view.showMessage("Account not found");
            return;
        }

        try {
            AccountWithPerson toggledAccount = new AccountWithPerson(
                    account.getAccountId(),
                    account.getPersonId(),
                    account.getUsername(),
                    account.getPasswordHash(),
                    !account.getActive(), // Toggle
                    account.getName(),
                    account.getEmail(),
                    account.getRole()
            );

            super.personClient.sendToServer(new ClientRequest("UPDATE_ACCOUNT", toggledAccount));
            accountCache.put(toggledAccount.getAccountId(), toggledAccount);

            view.showMessage("Account " + (!account.getActive() ? "activated" : "deactivated") + " successfully!");

        } catch (Exception e) {
            view.showMessage("Error updating account: " + e.getMessage());
        }
    }

    // 4. Method for deleting account (called from confirmation dialog)
    public void deleteAccount(int accountId) {
        try {
            super.personClient.sendToServer(new ClientRequest("DELETE_ACCOUNT", accountId));
            accountCache.remove(accountId);
            view.showMessage("Account deleted successfully!");
            loadAccounts(); // Refresh the list
        } catch (IOException e) {
            view.showMessage("Error deleting account: " + e.getMessage());
        }
    }

    public AccountWithPerson getAccountById(int accountId) {
        return accountCache.get(accountId);
    }

    public void requestAccountData(int accountId) {
        try {
            super.personClient.sendToServer(new ClientRequest("EDIT_ACC", accountId));
        } catch (IOException e) {
            view.showMessage("Error sending request: " + e.getMessage());
        }
    }

    public void updateAccountSimple(int accountId, String username, boolean active) {
        AccountWithPerson account = accountCache.get(accountId);
        if (account == null) {
            view.showMessage("Account not found");
            return;
        }

        try {
            AccountWithPerson updatedAccount = new AccountWithPerson(
                    account.getAccountId(),
                    account.getPersonId(),
                    username,
                    account.getPasswordHash(),
                    active,
                    account.getName(),
                    account.getEmail(),
                    account.getRole()
            );

            super.personClient.sendToServer(new ClientRequest("UPDATE_ACCOUNT", updatedAccount));
            accountCache.put(updatedAccount.getAccountId(), updatedAccount);

            view.showMessage("Account updated successfully!");
            loadAccounts(); // Refresh the list

        } catch (Exception e) {
            view.showMessage("Error updating account: " + e.getMessage());
        }
    }

    public boolean validateAccountData(String username, String password,
                                       String name, String email) {
        StringBuilder errors = new StringBuilder();

        if (username == null || username.trim().isEmpty()) {
            errors.append("• Username is required\n");
        }
        if (password == null || password.isEmpty()) {
            errors.append("• Password is required\n");
        }
        if (name == null || name.trim().isEmpty()) {
            errors.append("• Full name is required\n");
        }
        if (email == null || !isValidEmail(email.trim())) {
            errors.append("• Valid email is required\n");
        }

        if (errors.length() > 0) {
            view.showMessage("Please fix the following errors:\n\n" + errors.toString());
            return false;
        }
        return true;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }


    public void loadAccounts() {
        try {
            super.personClient.sendToServer(new ClientRequest("GET_ALL_ACCOUNTS", null));
        } catch (IOException e) {
            view.showMessage("Error sending request: " + e.getMessage());
        }
    }

    public void updateAccounts(List<AccountWithPerson> results) {
        view.showAccounts(results);
        for (AccountWithPerson account : results) {
            accountCache.put(account.getAccountId(), account);
        }
    }

    @Override
    public void onEmployeeReservations(List<Reservation> reservations) {
    }

    @Override
    public void onReservationValidated(Object data) {
    }

    @Override
    public void onReservationCancelledByEmployee(Object data) {
    }

    @Override
    public void onReservationUpdated(Object data) {
    }

    @Override
    public void showMessage(String msg) {

    }

    public void onGetAccountResponse(Object accountData) {
        if (accountData instanceof AccountWithPerson) {
            AccountWithPerson account = (AccountWithPerson) accountData;
            accountCache.put(account.getAccountId(), account);
        } else if (accountData instanceof String) {
            view.showMessage((String) accountData);
        }
    }

    public void onDeletion(String response) {
        view.showMessage(response);
        loadAccounts();
    }

    public void onAccAdded(String response) {
        view.showMessage(response);
        loadAccounts();
    }

    public void onAccountsUpdated(List<AccountWithPerson> accounts) {
        view.showAccounts(accounts);
        for (AccountWithPerson account : accounts) {
            accountCache.put(account.getAccountId(), account);
        }
    }
}