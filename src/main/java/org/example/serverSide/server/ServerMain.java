package org.example.serverSide.server;

import org.example.serverSide.server.serverController.AppController;
import org.example.serverSide.server.serverController.AppServer;
import org.example.serverSide.server.serverModel.repositories.*;

import java.sql.Connection;
import java.sql.SQLException;



public class ServerMain {

    public static void main(String[] args) throws SQLException {
        Connection conn = ConnectionFactory.getConnection();
        ScheduleRouteRepository scRepo =
                new ScheduleRouteRepository(
                        conn
                );
scRepo.checkTimeZone();
        PersonRepository personRepo =
                new PersonRepository(
                       conn
                );
        AccountRepository accountRepo = new AccountRepository(conn);
        RoleRepository roleRepo = new RoleRepository(conn);
        ReservationRepository reservationRepository = new ReservationRepository(conn);
        ScheduleRepository scheduleRepository = new ScheduleRepository(conn);
        RouteRepository routeRepository = new RouteRepository(conn);
        AppServer server = new AppServer(5555);
        AppController controller =
                new AppController(server, scRepo, personRepo, roleRepo, accountRepo, reservationRepository, scheduleRepository, routeRepository);

        server.setController(controller);

        try {
            server.listen();
            System.out.println("Server started on port 5555");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
