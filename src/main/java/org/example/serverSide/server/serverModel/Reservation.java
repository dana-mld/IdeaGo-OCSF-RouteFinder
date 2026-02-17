package org.example.serverSide.server.serverModel;


import java.sql.Timestamp;
import java.time.LocalDateTime;

public class Reservation implements java.io.Serializable{
    private static final long serialVersionUID = 1L;

    private int reservationId;
    private int accountId;
    private int scheduleId;
    private int seats;
    private LocalDateTime reservedAt;

    public Reservation(int reservationId, int accountId, int scheduleId, int seats, LocalDateTime reservedAt) {
        this.reservationId = reservationId;
        this.accountId = accountId;
        this.scheduleId = scheduleId;
        this.seats = seats;
        this.reservedAt = reservedAt;
    }

    public Reservation(int accountId, int scheduleId, int seats) {
        this(0, accountId, scheduleId, seats, null);
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public void setReservedAt(LocalDateTime reservedAt) {
        this.reservedAt = reservedAt;
    }

    public Object getStatus() {
        return "status";
    }
}
