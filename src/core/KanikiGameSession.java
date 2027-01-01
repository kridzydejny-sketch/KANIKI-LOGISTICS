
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

    public YutongD14VehicleSystem getVehicleSystem() {
        return vehicleSystem;
    }

    public VehicleRoadConditionSystem getRoadConditionSystem() {
        return roadConditionSystem;
    }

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
