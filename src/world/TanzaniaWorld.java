package world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * KANIKI LOGISTICS
 * TANZANIA WORLD ROUTE NETWORK
 * Java 8 compatible.
 *
 * This is the logical route network.
 * It is not yet the 3D road or terrain system.
 */
public final class TanzaniaWorld {

    public enum RoadType {
        HIGHWAY,
        MOUNTAIN_ROAD,
        GRAVEL_ROAD,
        RURAL_ROAD
    }

    public static final class City {
        private final String id;
        private final String name;
        private final String region;

        public City(String id, String name, String region) {
            this.id = id;
            this.name = name;
            this.region = region;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getRegion() { return region; }
    }

    public static final class Route {
        private final String fromId;
        private final String toId;
        private final double distanceKm;
        private final RoadType roadType;

        public Route(String fromId, String toId,
                     double distanceKm, RoadType roadType) {
            this.fromId = fromId;
            this.toId = toId;
            this.distanceKm = distanceKm;
            this.roadType = roadType;
        }

        public String getFromId() { return fromId; }
        public String getToId() { return toId; }
        public double getDistanceKm() { return distanceKm; }
        public RoadType getRoadType() { return roadType; }
    }

    private final List<City> cities = new ArrayList<City>();
    private final List<Route> routes = new ArrayList<Route>();

    public TanzaniaWorld() {
        buildCities();
        buildRoutes();
    }

    private void buildCities() {
        addCity("DAR", "Dar es Salaam", "Dar es Salaam");
        addCity("KIB", "Kibaha", "Pwani");
        addCity("MOR", "Morogoro", "Morogoro");
        addCity("MIK", "Mikumi", "Morogoro");
        addCity("IRI", "Iringa", "Iringa");
        addCity("DOD", "Dodoma", "Dodoma");
        addCity("SIN", "Singida", "Singida");
        addCity("SHI", "Shinyanga", "Shinyanga");
        addCity("MWZ", "Mwanza", "Mwanza");
        addCity("MBE", "Mbeya", "Mbeya");
        addCity("TAN", "Tanga", "Tanga");
        addCity("LUS", "Lushoto", "Tanga");
        addCity("MOS", "Moshi", "Kilimanjaro");
        addCity("ARU", "Arusha", "Arusha");
    }

    private void buildRoutes() {
        addRoute("DAR", "KIB", 40, RoadType.HIGHWAY);
        addRoute("KIB", "MOR", 175, RoadType.HIGHWAY);
        addRoute("MOR", "MIK", 105, RoadType.HIGHWAY);
        addRoute("MIK", "IRI", 200, RoadType.HIGHWAY);
        addRoute("IRI", "MBE", 330, RoadType.HIGHWAY);
        addRoute("MIK", "DOD", 300, RoadType.HIGHWAY);
        addRoute("DOD", "SIN", 230, RoadType.HIGHWAY);
        addRoute("SIN", "SHI", 230, RoadType.HIGHWAY);
        addRoute("SHI", "MWZ", 160, RoadType.HIGHWAY);
        addRoute("DAR", "TAN", 350, RoadType.HIGHWAY);
        addRoute("TAN", "LUS", 110, RoadType.MOUNTAIN_ROAD);
        addRoute("TAN", "MOS", 250, RoadType.HIGHWAY);
        addRoute("MOS", "ARU", 80, RoadType.HIGHWAY);
    }

    private void addCity(String id, String name, String region) {
        cities.add(new City(id, name, region));
    }

    private void addRoute(String from, String to,
                          double distance, RoadType type) {
        routes.add(new Route(from, to, distance, type));
    }

    public City findCity(String id) {
        if (id == null) return null;

        for (City city : cities) {
            if (city.getId().equalsIgnoreCase(id)) {
                return city;
            }
        }
        return null;
    }

    public List<Route> getRoutesFrom(String cityId) {
        List<Route> result = new ArrayList<Route>();

        if (cityId == null) return result;

        for (Route route : routes) {
            if (route.getFromId().equalsIgnoreCase(cityId)
                    || route.getToId().equalsIgnoreCase(cityId)) {
                result.add(route);
            }
        }

        return result;
    }

    public List<City> getCities() {
        return Collections.unmodifiableList(cities);
    }

    public List<Route> getRoutes() {
        return Collections.unmodifiableList(routes);
    }

    public int getCityCount() {
        return cities.size();
    }

    public int getRouteCount() {
        return routes.size();
    }
}