
package vehicle;

import world.RoadEnvironmentSystem;

/**
 * KANIKI LOGISTICS
 * YUTONG D14 - CENTRAL VEHICLE SYSTEM
 *
 * Integrates driving, dynamics, road conditions,
 * vehicle maintenance, component wear, hazards,
 * dashboard, lighting and passenger services.
 *
 * Java 8 compatible.
 */
public final class YutongD14VehicleSystem {

    private final YutongD14State state;
    private final YutongD14DrivingController drivingController;
    private final YutongD14VehicleDynamics dynamics;
    private final BusLightingCustomization lighting;
    private final PassengerServiceSystem passengerService;
    private final RoadEnvironmentSystem roadEnvironment;
    private final VehicleMaintenanceSystem maintenanceSystem;

    private boolean initialized;
    private float engineTemperatureC;

    public YutongD14VehicleSystem() {
        state = new YutongD14State();
        drivingController = new YutongD14DrivingController(state);
        dynamics = new YutongD14VehicleDynamics();
        lighting = new BusLightingCustomization();
        passengerService = new PassengerServiceSystem();
        roadEnvironment = new RoadEnvironmentSystem();

        maintenanceSystem = new VehicleMaintenanceSystem(state);

        engineTemperatureC = 25.0f;
        initialized = true;
    }

    /** Main update called once per game frame. */
    public synchronized void update(float deltaSeconds) {
        if (!initialized
                || Float.isNaN(deltaSeconds)
                || Float.isInfinite(deltaSeconds)
                || deltaSeconds <= 0.0f) {
            return;
        }

        float dt = Math.min(deltaSeconds, 0.25f);

        float previousOdometer = state.getOdometerKm();

        drivingController.update(dt);

        dynamics.setDrivingInputs(
            drivingController.getSteering(),
            drivingController.getBrake()
        );

        dynamics.update(
            dt,
            Math.abs(state.getSpeedKmh()),
            state.getSuspensionHealth()
        );

        roadEnvironment.update(
            Math.abs(state.getSpeedKmh()),
            dt
        );

        maintenanceSystem.update(
            previousOdometer,
            state.getOdometerKm(),
            getRoadWearFactor()
        );

        updateEngineTemperature(dt);
    }

    private float getRoadWearFactor() {
        RoadEnvironmentSystem.Surface surface =
            roadEnvironment.getSurface();

        if (surface == null) {
            return 1.0f;
        }

        switch (surface) {
            case GRAVEL:
                return 1.4f;

            case DIRT:
                return 1.7f;

            case MUD:
                return 2.0f;

            case ASPHALT:
            default:
                return 1.0f;
        }
    }

    private void updateEngineTemperature(float dt) {
        if (state.isEngineRunning()) {
            float speedFactor =
                Math.abs(state.getSpeedKmh()) / 100.0f;

            float target = 82.0f + speedFactor * 12.0f;

            if (state.getEngineHealth() < 40.0f) {
                target += 15.0f;
            }

            engineTemperatureC +=
                (target - engineTemperatureC) * dt * 0.08f;
        } else {
            engineTemperatureC +=
                (25.0f - engineTemperatureC) * dt * 0.05f;
        }

        engineTemperatureC = Math.max(
            20.0f,
            Math.min(150.0f, engineTemperatureC)
        );
    }

    // ENGINE AND DRIVING

    public boolean startEngine() {
        return drivingController.startEngine();
    }

    public void stopEngine() {
        drivingController.stopEngine();
    }

    public void setAccelerator(float value) {
        drivingController.setAccelerator(value);
    }

    public void setBrake(float value) {
        drivingController.setBrake(value);
    }

    public void setSteering(float value) {
        drivingController.setSteering(value);
    }

    public void setHandbrake(boolean active) {
        drivingController.setHandbrake(active);
    }

    public void selectGear(int gear) {
        drivingController.selectGear(gear);
    }

    // ROAD AND WEATHER

    public synchronized void setRoadSurface(
            RoadEnvironmentSystem.Surface surface) {
        roadEnvironment.setSurface(surface);
    }

    public synchronized void setWeather(
            RoadEnvironmentSystem.Weather weather) {
        roadEnvironment.setWeather(weather);
    }

    public RoadEnvironmentSystem getRoadEnvironment() {
        return roadEnvironment;
    }

    public float getVehicleDirtiness() {
        return roadEnvironment.getTotalDirtiness();
    }

    public float getVehicleDustLevel() {
        return roadEnvironment.getDustLevel();
    }

    public float getVehicleMudLevel() {
        return roadEnvironment.getMudLevel();
    }

    public float getVehicleTyreGrip() {
        return roadEnvironment.getTyreGrip();
    }

    public float getRoadVisibility() {
        return roadEnvironment.getVisibility();
    }

    public synchronized void washVehicleExterior() {
        roadEnvironment.washVehicle();
    }

    // VEHICLE MAINTENANCE

    public VehicleMaintenanceSystem getMaintenanceSystem() {
        return maintenanceSystem;
    }

    public float getOilLife() {
        return maintenanceSystem.getOilLife();
    }

    public VehicleMaintenanceSystem.ServiceStatus getOilServiceStatus() {
        return maintenanceSystem.getServiceStatus(
            VehicleMaintenanceSystem.ServiceType.OIL_CHANGE
        );
    }

    public VehicleMaintenanceSystem.ServiceStatus getEngineServiceStatus() {
        return maintenanceSystem.getServiceStatus(
            VehicleMaintenanceSystem.ServiceType.ENGINE_SERVICE
        );
    }

    public VehicleMaintenanceSystem.ServiceStatus getBrakeServiceStatus() {
        return maintenanceSystem.getServiceStatus(
            VehicleMaintenanceSystem.ServiceType.BRAKE_INSPECTION
        );
    }

    public VehicleMaintenanceSystem.ServiceStatus getTyreServiceStatus() {
        return maintenanceSystem.getServiceStatus(
            VehicleMaintenanceSystem.ServiceType.TYRE_INSPECTION
        );
    }

    public VehicleMaintenanceSystem.ServiceStatus getSuspensionServiceStatus() {
        return maintenanceSystem.getServiceStatus(
            VehicleMaintenanceSystem.ServiceType.SUSPENSION_INSPECTION
        );
    }

    // ROAD HAZARDS

    public RoadHazardSystem.HazardResponse evaluateHazard(
            RoadHazardSystem.Hazard hazard) {

        return RoadHazardSystem.evaluate(
            hazard,
            state.getSpeedKmh()
        );
    }

    public synchronized void applyHazardImpact(
            RoadHazardSystem.Hazard hazard) {

        if (hazard == null) return;

        float impactSpeed = Math.abs(state.getSpeedKmh());

        RoadHazardSystem.applyImpact(
            state,
            hazard,
            impactSpeed
        );

        if (hazard.type == RoadHazardSystem.TYPE_SPEED_BUMP) {
            dynamics.applySpeedBump(
                impactSpeed,
                hazard.heightMetres,
                state.getSuspensionHealth()
            );
        }
    }

    // PASSENGER SERVICES

    public boolean announcePassengerService(int serviceType) {
        return passengerService.announceService(serviceType);
    }

    public boolean startPassengerService() {
        if (!passengerService.startService()) {
            return false;
        }

        passengerService.activateComfortMode(state);
        return true;
    }

    public void updatePassengerService(float progressIncrement) {
        passengerService.updateService(progressIncrement);
    }

    public void cancelPassengerService(String reason) {
        passengerService.cancelService(reason);
    }

    public void setHostAvailable(boolean available) {
        passengerService.setHostAvailable(available);
    }

    // DASHBOARD

    public YutongD14Dashboard.Snapshot getDashboardSnapshot() {
        return YutongD14Dashboard.capture(
            state,
            engineTemperatureC
        );
    }

    public float getEngineTemperatureC() {
        return engineTemperatureC;
    }

    // SYSTEM ACCESS

    public boolean isInitialized() {
        return initialized;
    }

    public YutongD14State getState() {
        return state;
    }

    public YutongD14DrivingController getDrivingController() {
        return drivingController;
    }

    public YutongD14VehicleDynamics getDynamics() {
        return dynamics;
    }

    public BusLightingCustomization getLighting() {
        return lighting;
    }

    public PassengerServiceSystem getPassengerService() {
        return passengerService;
    }

    public void resetTrip() {
        state.resetTrip();
    }
}
