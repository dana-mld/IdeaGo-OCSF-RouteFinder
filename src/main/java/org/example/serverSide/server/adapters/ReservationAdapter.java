package org.example.serverSide.server.adapters;


import org.example.serverSide.server.serverModel.Reservation;
import org.example.serverSide.server.serverModel.repositories.ResultSetAdapter;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ReservationAdapter implements ResultSetAdapter<Reservation> {

    @Override
    public Reservation adapt(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getInt("reservation_id"),
                rs.getInt("account_id"),
                rs.getInt("schedule_id"),
                rs.getInt("seats"),
                rs.getTimestamp("reserved_at").toLocalDateTime()
        );
    }
}