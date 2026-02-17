package org.example.serverSide.server.serverModel;

import java.io.Serializable;
import java.util.List;

public class SearchResults implements Serializable {
    private static final long serialVersionUID = 1L;

    List<ScheduleWithRoute> directRoutes;

    public List<ScheduleWithRoute> getDirectRoutes() {
        return directRoutes;
    }

    public void setDirectRoutes(List<ScheduleWithRoute> directRoutes) {
        this.directRoutes = directRoutes;
    }

    public List<CompositeRoute> getCompositeRoutes() {
        return compositeRoutes;
    }

    public void setCompositeRoutes(List<CompositeRoute> compositeRoutes) {
        this.compositeRoutes = compositeRoutes;
    }

    List<CompositeRoute> compositeRoutes;
    public SearchResults(List<ScheduleWithRoute> directRoutes, List<CompositeRoute> compositeRoutes) {
        this.directRoutes = directRoutes;
        this.compositeRoutes = compositeRoutes;
    }

}
