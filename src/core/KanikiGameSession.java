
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

import world.TanzaniaWorld;
import world.RouteTripSystem;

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
    private final RouteTripSystem tripSystem;

    private TanzaniaWorld.Route selectedRoute;

    private boolean sessionStarted;
    private boolean paused;
    private boolean closed;

    public KanikiGameSession() {

        vehicleSystem = new YutongD14VehicleSystem();

        businessSystem = new BusinessManagementSystem(0.0);

        employeeSystem = new EmployeeManagementSystem(
                businessSystem.getEconomy());

        fleetSystem = new FleetManagementSystem(
                businessSystem, employeeSystem);

        dealershipSystem = new VehicleDealershipSystem(
                fleetSystem);

        garageSystem = new GarageManagementSystem(
                fleetSystem,
                businessSystem.getEconomy());

        playerGarageSystem = new PlayerVehicleGarageSystem(
                vehicleSystem,
                businessSystem.getEconomy());

        fuelStationSystem = new FuelStationManagementSystem(
                businessSystem.getEconomy());

        roadConditionSystem = new VehicleRoadConditionSystem(
                fleetSystem);

        carWashSystem = new CarWashManagementSystem(
                fleetSystem,
                businessSystem.getEconomy(),
                roadConditionSystem,
                vehicleSystem);

        tanzaniaWorld = new TanzaniaWorld();
        tripSystem = new RouteTripSystem();
    }

    public synchronized boolean startSession() {

        if (closed) {
            return false;
        }

        sessionStarted = true;
        paused = false;

        return true;
    }

    public synchronized void update(float deltaSeconds) {

        if (!sessionStarted || paused || closed) {
            return;
        }

        float dt = Math.min(
                Math.max(deltaSeconds, 0f),
                0.25f);

        vehicleSystem.update(dt);

        float speedKmh = Math.abs(
                vehicleSystem.getState().getSpeedKmh());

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

    // VEHICLE SYSTEM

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

    // TANZANIA WORLD

    public TanzaniaWorld getTanzaniaWorld() {
        return tanzaniaWorld;
    }

    // ROUTE SELECTION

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

    // TRIP SYSTEM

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
