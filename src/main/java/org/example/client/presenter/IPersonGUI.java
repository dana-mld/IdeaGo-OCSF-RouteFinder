package org.example.client.presenter;

public interface IPersonGUI {
    int getPersonID();
    String getPersonName();
    String getPersonEmail();
    String getPersonRole();
    void displayMessage(String message);
    void clearFields();
}