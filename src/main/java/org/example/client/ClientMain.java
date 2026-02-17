package org.example.client;

import org.example.client.presenter.LoginPresenter;
import org.example.client.presenter.PersonClient;
import org.example.client.view.VisitatorGUI;

import javax.swing.*;


import javax.swing.SwingUtilities;
import org.example.client.view.LoginGUI;

public class ClientMain {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            PersonClient client =
                    new PersonClient("localhost", 5555);



            new VisitatorGUI(client);
        });
    }
}