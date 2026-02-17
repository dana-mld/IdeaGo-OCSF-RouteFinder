package org.example.serverSide.server.serverController;


import org.example.serverSide.server.ConnectionToClient;
import org.example.serverSide.server.serverModel.*;
import org.example.serverSide.server.serverModel.repositories.ScheduleRepository;
import java.io.IOException;
import java.util.List;

public class ScheduleController {

    private ScheduleRepository scheduleRepository;

    public ScheduleController(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    public void handleGetSchedules(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling GET_SCHEDULES request");

        try {
            List<Schedule> schedules = scheduleRepository.findAll();

            ServerResponse response = new ServerResponse("SCHEDULES_LIST", schedules);
            client.sendToClient(response);

            System.out.println("Sent " + schedules.size() + " schedules to client");

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(client, "Error fetching schedules: " + e.getMessage());
        }
    }

    public void handleGetScheduleById(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling GET_SCHEDULE_BY_ID request");

        try {
            Integer scheduleId = (Integer) request.getData();

            if (scheduleId == null) {
                sendErrorResponse(client, "Schedule ID is required");
                return;
            }

            Schedule schedule = scheduleRepository.findById(scheduleId);

            if (schedule != null) {
                ServerResponse response = new ServerResponse("SCHEDULE_DETAILS", schedule);
                client.sendToClient(response);
            } else {
                sendErrorResponse(client, "Schedule not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(client, "Error fetching schedule: " + e.getMessage());
        }
    }

    public void handleGetSchedulesByRoute(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling GET_SCHEDULES_BY_ROUTE request");

        try {
            Integer routeId = (Integer) request.getData();

            if (routeId == null) {
                sendErrorResponse(client, "Route ID is required");
                return;
            }

            List<Schedule> schedules = scheduleRepository.findByRouteId(routeId);

            ServerResponse response = new ServerResponse("SCHEDULES_BY_ROUTE", schedules);
            client.sendToClient(response);

            System.out.println("Sent " + schedules.size() + " schedules for route ID: " + routeId);

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(client, "Error fetching schedules by route: " + e.getMessage());
        }
    }

    public void handleAddSchedule(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling ADD_SCHEDULE request");

        try {
            Schedule newSchedule = (Schedule) request.getData();

            if (newSchedule.getRouteId() <= 0 || newSchedule.getTransportId() <= 0 ||
                    newSchedule.getDepartureTime() == null || newSchedule.getArrivalTime() == null ||
                    newSchedule.getPrice() == null) {
                sendErrorResponse(client, "Missing required schedule data");
                return;
            }

            if (newSchedule.getArrivalTime().isBefore(newSchedule.getDepartureTime())) {
                sendErrorResponse(client, "Arrival time must be after departure time");
                return;
            }

            int scheduleId = scheduleRepository.insert(newSchedule);

            if (scheduleId > 0) {
                newSchedule.setId(scheduleId);
                ServerResponse response = new ServerResponse("SCHEDULE_ADDED", newSchedule);
                client.sendToClient(response);
                System.out.println("Added new schedule with ID: " + scheduleId);
            } else {
                sendErrorResponse(client, "Failed to add schedule");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(client, "Error adding schedule: " + e.getMessage());
        }
    }

    public void handleUpdateSchedule(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling UPDATE_SCHEDULE request");

        try {
            Schedule updatedSchedule = (Schedule) request.getData();

            if (updatedSchedule.getScheduleId() <= 0) {
                sendErrorResponse(client, "Schedule ID is required");
                return;
            }

            Schedule existingSchedule = scheduleRepository.findById(updatedSchedule.getScheduleId());
            if (existingSchedule == null) {
                sendErrorResponse(client, "Schedule not found");
                return;
            }

            if (updatedSchedule.getRouteId() <= 0 || updatedSchedule.getTransportId() <= 0 ||
                    updatedSchedule.getDepartureTime() == null || updatedSchedule.getArrivalTime() == null ||
                    updatedSchedule.getPrice() == null) {
                sendErrorResponse(client, "Missing required schedule data");
                return;
            }

            if (updatedSchedule.getArrivalTime().isBefore(updatedSchedule.getDepartureTime())) {
                sendErrorResponse(client, "Arrival time must be after departure time");
                return;
            }

            boolean success = scheduleRepository.update(updatedSchedule);

            if (success) {
                Schedule resultSchedule = scheduleRepository.findById(updatedSchedule.getScheduleId());
                ServerResponse response = new ServerResponse("SCHEDULE_UPDATED", resultSchedule);
                client.sendToClient(response);
                System.out.println("Updated schedule with ID: " + updatedSchedule.getScheduleId());
            } else {
                sendErrorResponse(client, "Failed to update schedule");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(client, "Error updating schedule: " + e.getMessage());
        }
    }

    public void handleDeleteSchedule(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling DELETE_SCHEDULE request");

        try {
            Integer scheduleId = (Integer) request.getData();

            if (scheduleId == null || scheduleId <= 0) {
                sendErrorResponse(client, "Valid schedule ID is required");
                return;
            }

            Schedule scheduleToDelete = scheduleRepository.findById(scheduleId);
            if (scheduleToDelete == null) {
                sendErrorResponse(client, "Schedule not found");
                return;
            }

            if (scheduleRepository.hasDependencies(scheduleId)) {
                sendErrorResponse(client,
                        "Cannot delete schedule: it has associated reservations. Delete reservations first.");
                return;
            }

            boolean success = scheduleRepository.delete(scheduleId);

            if (success) {
                ServerResponse response = new ServerResponse("SCHEDULE_DELETED", scheduleToDelete);
                client.sendToClient(response);
                System.out.println("Deleted schedule with ID: " + scheduleId);
            } else {
                sendErrorResponse(client, "Failed to delete schedule");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(client, "Error deleting schedule: " + e.getMessage());
        }
    }

    public void handleGetUpcomingSchedules(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling GET_UPCOMING_SCHEDULES request");

        try {
            List<Schedule> schedules = scheduleRepository.findUpcoming();

            ServerResponse response = new ServerResponse("UPCOMING_SCHEDULES", schedules);
            client.sendToClient(response);

            System.out.println("Sent " + schedules.size() + " upcoming schedules to client");

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(client, "Error fetching upcoming schedules: " + e.getMessage());
        }
    }

    private void sendErrorResponse(ConnectionToClient client, String errorMessage) {
        try {
            ServerResponse errorResponse = new ServerResponse("ERROR", errorMessage);
            client.sendToClient(errorResponse);
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }
}