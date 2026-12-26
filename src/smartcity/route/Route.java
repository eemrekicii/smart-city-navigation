package smartcity.route;

import java.util.List;

/** A found route: the locations in travel order and the total length. */
public record Route(List<String> stops, double km) {

    public Route {
        stops = List.copyOf(stops);
    }

    /** Number of road segments driven. */
    public int segments() {
        return stops.size() - 1;
    }
}
