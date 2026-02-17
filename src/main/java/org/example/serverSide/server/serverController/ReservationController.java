package org.example.serverSide.server.serverController;

import org.example.serverSide.server.ConnectionToClient;
import org.example.serverSide.server.serverModel.ClientRequest;
import org.example.serverSide.server.serverModel.Reservation;
import org.example.serverSide.server.serverModel.ServerResponse;
import org.example.serverSide.server.serverModel.SessionUser;
import org.example.serverSide.server.serverModel.repositories.ReservationRepository;
import org.example.serverSide.server.serverModel.repositories.ScheduleRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReservationController {

    private ReservationRepository reservationRepo;
    private ScheduleRepository scheduleRepo;
    public ReservationController(ReservationRepository reservationRepo, ScheduleRepository scheduleRepo) {
        this.reservationRepo = reservationRepo;
        this.scheduleRepo = scheduleRepo;
    }
    public void handleMakeReservation(ClientRequest req, ConnectionToClient client) {
        try {
            Reservation r = (Reservation) req.getData();

            SessionUser user = (SessionUser) client.getInfo("user");
            if (user == null) {
                client.sendToClient(new ServerResponse("MAKING_RESERVATION", "No user logged in"));
                return;
            }

            r.setAccountId(user.getAccountId());

            boolean success = reservationRepo.addReservation(r);

            client.sendToClient(success ? new ServerResponse("MAKING_RESERVATION", "Reservation succeeded") : new ServerResponse(null, "Reservation did not succeed"));
        } catch (IOException e) {
            System.err.println("Error making reservation: " + e.getMessage());
        }
    }


    public void handleGetReservationHistory(ClientRequest req, ConnectionToClient client) {
        try {
            Integer accountId = (Integer) req.getData();
            List<Reservation> reservations = reservationRepo.findByAccountId(accountId);

            System.out.println("Found " + reservations.size() + " reservations");

            List<String[]> historyData = new ArrayList<>();

            for (Reservation reservation : reservations) {

                String[] row = new String[8];
                row[0] = String.valueOf(reservation.getReservationId());
                row[1] = "Route info here";
                row[2] = reservation.getReservedAt().toString();
                row[3] = String.valueOf(reservation.getSeats());
                row[4] = "Standard";
                row[5] = "Confirmed";
                row[6] = "€" + getPriceForReservation(reservation);
                row[7] = getTravelDateForReservation(reservation);
                System.out.println(Arrays.toString(row));
                historyData.add(row);
            }

            ServerResponse serverResponse = new ServerResponse("RESERVATION_HISTORY", historyData);
            client.sendToClient(serverResponse);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            try {
                client.sendToClient(new ServerResponse("ERROR", "Failed to get history"));
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private String getPriceForReservation(Reservation reservation) {
        return scheduleRepo.findPriceById(reservation.getScheduleId()) ;
    }

    private String getTravelDateForReservation(Reservation reservation) {
        return scheduleRepo.findDate(reservation.getScheduleId());
    }

    public void handleGetReservations(ClientRequest request, ConnectionToClient client) throws IOException {
        List <Reservation> reservations = reservationRepo.findAll();
        ServerResponse serverResponse = new ServerResponse("RESERVATIONS", reservations);
        client.sendToClient(serverResponse);
    }
}
