package org.example.client.view;

import org.example.serverSide.server.serverModel.AccountWithPerson;

public class AccountTableAdapter {
    public static Object[] toRow(AccountWithPerson a) {
        return new Object[]{
                a.getAccountId(),
                a.getUsername(),
                a.getName(),
                a.getEmail(),
                a.getActive()
        };
    }
}
