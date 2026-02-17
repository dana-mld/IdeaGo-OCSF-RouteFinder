package org.example.client.presenter;

import org.example.client.view.RouteRow;
import org.example.serverSide.server.serverModel.Schedule;
import org.example.serverSide.server.serverModel.ScheduleWithRoute;
import org.example.serverSide.server.serverModel.Transport;

import java.util.List;

public interface IVisitatorGUI {
    String getDepartureCity();
    String getArrivalCity();
    String getSelectedFilter();
    void showTransportList(List<RouteRow> results);
    void displayMessage(String msg);

}