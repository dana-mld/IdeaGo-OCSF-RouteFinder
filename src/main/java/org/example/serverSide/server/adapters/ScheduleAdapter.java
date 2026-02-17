package org.example.serverSide.server.adapters;


import org.example.serverSide.server.serverModel.Schedule;
import org.example.serverSide.server.serverModel.repositories.ResultSetAdapter;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ScheduleAdapter implements ResultSetAdapter<Schedule> {

    @Override
    public Schedule adapt(ResultSet rs) throws SQLException {
        int scheduleId = rs.getInt("schedule_id");
        int routeId = rs.getInt("route_id");
        int transportId = rs.getInt("transport_id");
        LocalDateTime departureTime = rs.getTimestamp("departure_time").toLocalDateTime();
        LocalDateTime arrivalTime = rs.getTimestamp("arrival_time").toLocalDateTime();
        BigDecimal price = rs.getBigDecimal("price");

        return new Schedule(scheduleId, routeId, transportId, departureTime, arrivalTime, price);
    }
}