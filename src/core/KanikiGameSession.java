
package core;

import java.util.List;

import business.BusinessManagementSystem;
import business.EmployeeManagementSystem;
import business.FleetManagementSystem;
import business.VehicleDealershipSystem;
import business.GarageManagementSystem;
import business.PlayerVehicleGarageSystem;
import business.FuelStationManagementSystem;
import business.CarWashManagementSystem;

import vehicle.YutongD14VehicleSystem;
import vehicle.VehicleRoadConditionSystem;
import vehicle.BusLightingCustomization;
import vehicle.PassengerServiceSystem;

import world.TanzaniaWorld;
import world.RouteTripSystem;
import world.TrafficVehicleSystem;
import world.TrafficCollisionResponse;

/**
 * KANIKI LOGISTICS
 * Central gameplay session controller.
 *
 * Owns the main game systems and coordinates their updates.
 * Java 8 compatible.
 */
public final class KanikiGameSession {

    // CORE SYSTEMS
    private final YutongD14VehicleSystem vehicleSystem;
    private final BusinessManagementSystem businessSystem;
    private final EmployeeManagementSystem employeeSystem;
    private final FleetManagementSystem fleetSystem;
    private final VehicleDealershipSystem dealershipSystem;
    private final GarageManagementSystem garageSystem;
    private final PlayerVehicleGarageSystem playerGarageSystem;
    private final FuelStationManagementSystem fuelStationSystem;
    private final VehicleRoadConditionSystem roadConditionSystem;
    private final CarWashManagementSystem carWashSystem;

    // WORLD AND ROUTES
    private final TanzaniaWorld tanzaniaWorld;
    private final RouteTripSystem tripSystem;

    // TRAFFIC AND COLLISION
    private final TrafficVehicleSystem trafficSystem;
    private final TrafficCollisionResponse collisionResponse;

    private TrafficVehicleSystem.CollisionType collisionState =
            TrafficVehicleSystem.CollisionType.NONE;

    // SESSION STATE
    private TanzaniaWorld.Route selectedRoute;

    private boolean sessionStarted;
    private boolean paused;
    private boolean closed;

    public KanikiGameSession() {

        vehicleSystem = new YutongD14VehicleSystem();

        businessSystem = new BusinessManagementSystem(0.0);

        employeeSystem = new EmployeeManagementSystem(
                businessSystem.getEconomy()
        );

        fleetSystem = new FleetManagementSystem(
                businessSystem,
                employeeSystem
        );

        dealershipSystem = new VehicleDealershipSystem(
                fleetSystem
        );

        garageSystem = new GarageManagementSystem(
                fleetSystem,
                businessSystem.getEconomy()
        );

        playerGarageSystem = new PlayerVehicleGarageSystem(
                vehicleSystem,
                businessSystem.getEconomy()
        );

        fuelStationSystem = new FuelStationManagementSystem(
                businessSystem.getEconomy()
        );

        roadConditionSystem = new VehicleRoadConditionSystem(
                fleetSystem
        );

        carWashSystem = new CarWashManagementSystem(
                fleetSystem,
                businessSystem.getEconomy(),
                roadConditionSystem,
                vehicleSystem
        );

        tanzaniaWorld = new TanzaniaWorld();

        tripSystem = new RouteTripSystem();

        trafficSystem = new TrafficVehicleSystem();

        collisionResponse = new TrafficCollisionResponse();
    }

    // =========================================
    // SESSION CONTROL
    // =========================================

    public synchronized boolean startSession() {

        if (closed) {
            return false;
        }

        sessionStarted = true;
        paused = false;

        return true;
    }

    /**
     * Updates the vehicle, trip and road systems.
     *
     * Traffic is deliberately updated separately through
     * updateTraffic(), so it is not updated twice per frame.
     */
    public synchronized void update(float deltaSeconds) {

        if (!sessionStarted || paused || closed) {
            return;
        }

        float dt = Math.min(
                Math.max(deltaSeconds, 0f),
                0.25f
        );

        // Update the vehicle only once.
        vehicleSystem.update(dt);

        float speedKmh = Math.abs(
                vehicleSystem.getState().getSpeedKmh()
        );

        tripSystem.update(dt, speedKmh);

        roadConditionSystem.removeSoldVehicleData();
    }

    public synchronized void pauseSession() {

        if (!closed && sessionStarted) {
            paused = true;
        }
    }

    public synchronized void resumeSession() {

        if (!closed && sessionStarted) {
            paused = false;
        }
    }

    public synchronized void closeSession() {

        paused = true;
        sessionStarted = false;
        closed = true;
    }

    public synchronized boolean isStarted() {
        return sessionStarted;
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    // =========================================
    // VEHICLE SYSTEM
    // =========================================

    public YutongD14VehicleSystem getVehicleSystem() {
        return vehicleSystem;
    }

    public VehicleRoadConditionSystem getRoadConditionSystem() {
        return roadConditionSystem;
    }

    public BusLightingCustomization getLightingSystem() {
        return vehicleSystem.getLighting();
    }

    public PassengerServiceSystem getPassengerServiceSystem() {
        return vehicleSystem.getPassengerService();
    }

    // =========================================
    // PASSENGER SERVICES
    // =========================================

    public synchronized boolean announcePassengerService(
            int serviceType) {

        if (!sessionStarted || paused || closed) {
            return false;
        }

        return vehicleSystem.announcePassengerService(
                serviceType
        );
    }

    public synchronized boolean startPassengerService() {

        if (!sessionStarted || paused || closed) {
            return false;
        }

        return vehicleSystem.startPassengerService();
    }

    public synchronized void updatePassengerService(
            float progressIncrement) {

        if (!sessionStarted || paused || closed) {
            return;
        }

        vehicleSystem.updatePassengerService(
                progressIncrement
        );
    }

    public synchronized void cancelPassengerService(
            String reason) {

        vehicleSystem.cancelPassengerService(reason);
    }

    public void setHostAvailable(boolean available) {
        vehicleSystem.setHostAvailable(available);
    }

    // =========================================
    // BUSINESS SYSTEMS
    // =========================================

    public BusinessManagementSystem getBusinessSystem() {
        return businessSystem;
    }

    public EmployeeManagementSystem getEmployeeSystem() {
        return employeeSystem;
    }

    public FleetManagementSystem getFleetSystem() {
        return fleetSystem;
    }

    public VehicleDealershipSystem getDealershipSystem() {
        return dealershipSystem;
    }

    public GarageManagementSystem getGarageSystem() {
        return garageSystem;
    }

    public PlayerVehicleGarageSystem getPlayerGarageSystem() {
        return playerGarageSystem;
    }

    public FuelStationManagementSystem getFuelStationSystem() {
        return fuelStationSystem;
    }

    public CarWashManagementSystem getCarWashSystem() {
        return carWashSystem;
    }

    // =========================================
    // TANZANIA WORLD
    // =========================================

    public TanzaniaWorld getTanzaniaWorld() {
        return tanzaniaWorld;
    }

    // =========================================
    // TRAFFIC SYSTEM
    // =========================================

    /**
     * Updates traffic and checks collision.
     * Call this exactly once per game frame.
     *
     * @param deltaSeconds frame time
     * @param playerX player vehicle horizontal position
     */
    public synchronized TrafficVehicleSystem.CollisionType updateTraffic(
            float deltaSeconds,
            float playerX) {

        if (!sessionStarted || paused || closed) {
            return collisionState;
        }

        float dt = Math.min(
                Math.max(deltaSeconds, 0f),
                0.25f
        );

        float speedKmh = Math.abs(
                vehicleSystem.getState().getSpeedKmh()
        );

        trafficSystem.update(dt, speedKmh);

        collisionState = trafficSystem.checkCollision(
                playerX,
                0f
        );

        collisionResponse.update(
                collisionState,
                vehicleSystem
        );

        return collisionState;
    }

    public TrafficVehicleSystem getTrafficSystem() {
        return trafficSystem;
    }

    public synchronized TrafficVehicleSystem.CollisionType
    getCollisionState() {

        return collisionState;
    }

    public synchronized int getTrafficVehicleCount() {
        return trafficSystem.getVehicleCount();
    }

    public synchronized void setTrafficEnabled(boolean enabled) {
        trafficSystem.setTrafficEnabled(enabled);
    }

    public synchronized boolean isTrafficEnabled() {
        return trafficSystem.isTrafficEnabled();
    }

    public synchronized void resetTrafficAndCollision() {

        trafficSystem.resetTraffic();

        collisionResponse.reset();

        collisionState =
                TrafficVehicleSystem.CollisionType.NONE;
    }

    // =========================================
    // ROUTE SELECTION
    // =========================================

    public synchronized boolean selectRoute(
            String fromCityId,
            String toCityId) {

        if (fromCityId == null || toCityId == null) {
            return false;
        }

        if (tripSystem.isTripActive()) {
            return false;
        }

        TanzaniaWorld.City from =
                tanzaniaWorld.findCity(fromCityId);

        TanzaniaWorld.City to =
                tanzaniaWorld.findCity(toCityId);

        if (from == null || to == null) {
            return false;
        }

        List<TanzaniaWorld.Route> routes =
                tanzaniaWorld.getRoutes();

        for (TanzaniaWorld.Route route : routes) {

            boolean sameDirection =
                    route.getFromId().equalsIgnoreCase(fromCityId)
                    && route.getToId().equalsIgnoreCase(toCityId);

            boolean reverseDirection =
                    route.getFromId().equalsIgnoreCase(toCityId)
                    && route.getToId().equalsIgnoreCase(fromCityId);

            if (sameDirection || reverseDirection) {

                selectedRoute = route;

                return true;
            }
        }

        return false;
    }

    public synchronized TanzaniaWorld.Route getSelectedRoute() {
        return selectedRoute;
    }

    public synchronized void clearSelectedRoute() {

        if (!tripSystem.isTripActive()) {
            selectedRoute = null;
        }
    }

    public synchronized boolean hasSelectedRoute() {
        return selectedRoute != null;
    }

    // =========================================
    // TRIP SYSTEM
    // =========================================

    public synchronized boolean startSelectedTrip() {

        if (!sessionStarted || paused || closed) {
            return false;
        }

        if (selectedRoute == null) {
            return false;
        }

        return tripSystem.startTrip(selectedRoute);
    }

    public synchronized void cancelTrip() {
        tripSystem.cancelTrip();
    }

    public RouteTripSystem getTripSystem() {
        return tripSystem;
    }
}
