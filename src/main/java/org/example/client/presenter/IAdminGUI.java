package org.example.client.presenter;

import org.example.serverSide.server.serverModel.AccountWithPerson;

import java.util.List;

public interface IAdminGUI {
    void showAccounts(List<AccountWithPerson> accounts);
    void showMessage(String message);
    int getSelectedAccountId();
}
