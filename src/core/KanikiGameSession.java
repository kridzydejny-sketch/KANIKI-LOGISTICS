
package core;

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

import world.TanzaniaWorld;

/**
 * KANIKI LOGISTICS
 * CENTRAL GAME SESSION
 * Java 8 compatible.
 */
public final class KanikiGameSession {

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
    private final TanzaniaWorld tanzaniaWorld;

    private TanzaniaWorld.Route selectedRoute;

    private boolean sessionStarted;
    private boolean paused;
    private boolean closed;
    private double elapsedSeconds;

    public KanikiGameSession() {

        vehicleSystem = new YutongD14VehicleSystem();

        businessSystem =
                new BusinessManagementSystem(0.0);

        employeeSystem =
                new EmployeeManagementSystem(
                        businessSystem.getEconomy());

        fleetSystem =
                new FleetManagementSystem(
                        businessSystem,
                        employeeSystem);

        dealershipSystem =
                new VehicleDealershipSystem(fleetSystem);

        garageSystem =
                new GarageManagementSystem(
                        fleetSystem,
                        businessSystem.getEconomy());

        playerGarageSystem =
                new PlayerVehicleGarageSystem(
                        vehicleSystem,
                        businessSystem.getEconomy());

        fuelStationSystem =
                new FuelStationManagementSystem(
                        businessSystem.getEconomy());

        roadConditionSystem =
                new VehicleRoadConditionSystem(fleetSystem);

        carWashSystem =
                new CarWashManagementSystem(
                        fleetSystem,
                        businessSystem.getEconomy(),
                        roadConditionSystem,
                        vehicleSystem);

        tanzaniaWorld = new TanzaniaWorld();

        selectedRoute = null;
        sessionStarted = false;
        paused = false;
        closed = false;
        elapsedSeconds = 0.0;
    }

    // SESSION CONTROL

    public synchronized boolean startSession() {
        if (closed || sessionStarted) return false;

        sessionStarted = true;
        paused = false;

        KanikiEventBus.publish(
                "GAME_SESSION_STARTED", null);

        return true;
    }

    public synchronized void update(float deltaSeconds) {

        if (!sessionStarted || paused || closed) return;

        if (Float.isNaN(deltaSeconds)
                || Float.isInfinite(deltaSeconds)
                || deltaSeconds <= 0.0f) {
            return;
        }

        float dt = Math.min(deltaSeconds, 0.25f);

        vehicleSystem.update(dt);
        roadConditionSystem.removeSoldVehicleData();

        elapsedSeconds += dt;
    }

    public synchronized void pauseSession() {
        if (!sessionStarted || paused || closed) return;

        paused = true;

        KanikiEventBus.publish(
                "GAME_SESSION_PAUSED", null);
    }

    public synchronized void resumeSession() {
        if (!sessionStarted || !paused || closed) return;

        paused = false;

        KanikiEventBus.publish(
                "GAME_SESSION_RESUMED", null);
    }

    public synchronized void closeSession() {
        if (closed) return;

        closed = true;
        paused = true;

        vehicleSystem.stopEngine();

        KanikiEventBus.publish(
                "GAME_SESSION_CLOSED", null);
    }

    // SESSION STATUS

    public synchronized boolean isStarted() {
        return sessionStarted;
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    public synchronized double getElapsedSeconds() {
        return elapsedSeconds;
    }

    // TANZANIA WORLD AND ROUTES

    public TanzaniaWorld getTanzaniaWorld() {
        return tanzaniaWorld;
    }

    public synchronized boolean selectRoute(
            String fromCityId,
            String toCityId) {

        if (closed || fromCityId == null || toCityId == null) {
            return false;
        }

        for (TanzaniaWorld.Route route :
                tanzaniaWorld.getRoutes()) {

            boolean forward =
                    route.getFromId().equalsIgnoreCase(fromCityId)
                    && route.getToId().equalsIgnoreCase(toCityId);

            boolean reverse =
                    route.getFromId().equalsIgnoreCase(toCityId)
                    && route.getToId().equalsIgnoreCase(fromCityId);

            if (forward || reverse) {
                selectedRoute = route;

                KanikiEventBus.publish(
                        "ROUTE_SELECTED", selectedRoute);

                return true;
            }
        }

        return false;
    }

    public synchronized TanzaniaWorld.Route getSelectedRoute() {
        return selectedRoute;
    }

    public synchronized void clearSelectedRoute() {
        selectedRoute = null;
    }

    // VEHICLE SYSTEMS

    public YutongD14VehicleSystem getVehicleSystem() {
        return vehicleSystem;
    }

    public VehicleRoadConditionSystem getRoadConditionSystem() {
        return roadConditionSystem;
    }

    // BUSINESS SYSTEMS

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
}
