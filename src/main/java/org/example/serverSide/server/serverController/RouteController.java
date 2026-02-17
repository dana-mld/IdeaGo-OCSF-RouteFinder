package org.example.serverSide.server.serverController;

import org.example.serverSide.server.ConnectionToClient;
import org.example.serverSide.server.serverModel.*;
import org.example.serverSide.server.serverModel.repositories.RouteRepository;
import org.example.serverSide.server.serverModel.repositories.ScheduleRouteRepository;

import java.io.IOException;
import java.util.List;

public class RouteController {

    public ScheduleRouteRepository scRepo;
    public RouteRepository rRepo;
    public RouteController(ScheduleRouteRepository scRepo, RouteRepository rRepo) {
        this.scRepo = scRepo;
        this.rRepo = rRepo;
    }
    public void handleSearchRoutes(Object req, ConnectionToClient client) {
        System.out.println("in route cpntroller");
        try {
            RouteSearch search = (RouteSearch) req;

            List<ScheduleWithRoute> directRoutes = scRepo.findByRouteStops(
                    search.getOrigin(),
                    search.getDestination(),
                    search.getDepartureAfter(),
                    search.getLocal()
            );
System.out.println("found direct " +  directRoutes.size());
            List<CompositeRoute> compositeRoutes = scRepo.findCompositeRoutes(
                    search.getOrigin(),
                    search.getDestination(),
                    search.getDepartureAfter(),
                    search.getMaxLegs(),
                    search.getMinutesBetween()
            );
            System.out.println("found comp " +  directRoutes.size());

            SearchResults results = new SearchResults(directRoutes, compositeRoutes);
            client.sendToClient(new ServerResponse("ROUTE_RESULTS", results));

        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    public void handleGetRoutes(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling GET_ROUTES request");

        try {

            List<Route> routes = rRepo.findAll();


            ServerResponse response = new ServerResponse("ROUTES_LIST", routes);
            client.sendToClient(response);

            System.out.println("Sent " + routes.size() + " routes to client");

        } catch (Exception e) {
            e.printStackTrace();
            try {
                client.sendToClient(new ServerResponse("ERROR", "Error fetching routes: " + e.getMessage()));
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }

    public void handleAddRoute(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling ADD_ROUTE request");

        try {
            Route newRoute = (Route) request.getData();

            if (newRoute.getOrigin() == null || newRoute.getDestination() == null || newRoute.getDistanceKm() == null) {
                client.sendToClient(new ServerResponse("ERROR", "Missing required route data"));
                return;
            }

            int routeId = rRepo.insert(newRoute);

            if (routeId > 0) {
                newRoute.setRouteId(routeId);
                client.sendToClient(new ServerResponse("ROUTE_ADDED", newRoute));
                System.out.println("Added new route with ID: " + routeId);
            } else {
                client.sendToClient(new ServerResponse("ERROR", "Failed to add route"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            try {
                client.sendToClient(new ServerResponse("ERROR", "Error adding route: " + e.getMessage()));
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }

    public void handleUpdateRoute(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling UPDATE_ROUTE request");

        try {
            Route updatedRoute = (Route) request.getData();

            if (updatedRoute.getRouteId() == null) {
                client.sendToClient(new ServerResponse("ERROR", "Route ID is required"));
                return;
            }

            Route existingRoute = rRepo.findById(updatedRoute.getRouteId());
            if (existingRoute == null) {
                client.sendToClient(new ServerResponse("ERROR", "Route not found"));
                return;
            }

            boolean success = rRepo.update(updatedRoute);

            if (success) {
                Route resultRoute = rRepo.findById(updatedRoute.getRouteId());
                client.sendToClient(new ServerResponse("ROUTE_UPDATED", resultRoute));
                System.out.println("Updated route with ID: " + updatedRoute.getRouteId());
            } else {
                client.sendToClient(new ServerResponse("ERROR", "Failed to update route"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            try {
                client.sendToClient(new ServerResponse("ERROR", "Error updating route: " + e.getMessage()));
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }

    public void handleDeleteRoute(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling DELETE_ROUTE request");

        try {
            Integer routeId = (Integer) request.getData();

            if (routeId == null) {
                client.sendToClient(new ServerResponse("ERROR", "Route ID is required"));
                return;
            }

            Route routeToDelete = rRepo.findById(routeId);
            if (routeToDelete == null) {
                client.sendToClient(new ServerResponse("ERROR", "Route not found"));
                return;
            }

            if (rRepo.hasDependencies(routeId)) {
                client.sendToClient(new ServerResponse("ERROR",
                        "Cannot delete route: it has associated schedules. Delete schedules first."));
                return;
            }

            boolean success = rRepo.delete(routeId);

            if (success) {
                client.sendToClient(new ServerResponse("ROUTE_DELETED", routeToDelete));
                System.out.println("Deleted route with ID: " + routeId);
            } else {
                client.sendToClient(new ServerResponse("ERROR", "Failed to delete route"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            try {
                client.sendToClient(new ServerResponse("ERROR", "Error deleting route: " + e.getMessage()));
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }


    public void handleGetRouteById(ClientRequest request, ConnectionToClient client) {
        System.out.println("Handling GET_ROUTE_BY_ID request");

        try {
            Integer routeId = (Integer) request.getData();

            if (routeId == null) {
                client.sendToClient(new ServerResponse("ERROR", "Route ID is required"));
                return;
            }

            Route route = rRepo.findById(routeId);

            if (route != null) {
                client.sendToClient(new ServerResponse("ROUTE_DETAILS", route));
            } else {
                client.sendToClient(new ServerResponse("ERROR", "Route not found"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            try {
                client.sendToClient(new ServerResponse("ERROR", "Error fetching route: " + e.getMessage()));
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }
}
