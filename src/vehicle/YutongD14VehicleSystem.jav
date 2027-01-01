
package vehicle;

/**
 * KANIKI LOGISTICS
 * YUTONG D14 - CENTRAL VEHICLE SYSTEM
 *
 * Coordinates driving, vehicle state, dynamics,
 * road hazards, dashboard, lighting and passenger services.
 *
 * Java 8 compatible.
 */
public final class YutongD14VehicleSystem {

    private final YutongD14State state;
    private final YutongD14DrivingController drivingController;
    private final YutongD14VehicleDynamics dynamics;
    private final BusLightingCustomization lighting;
    private final PassengerServiceSystem passengerService;

    private boolean initialized;
    private float engineTemperatureC;

    public YutongD14VehicleSystem() {
        state = new YutongD14State();
        drivingController = new YutongD14DrivingController(state);
        dynamics = new YutongD14VehicleDynamics();
        lighting = new BusLightingCustomization();
        passengerService = new PassengerServiceSystem();

        engineTemperatureC = 25.0f;
        initialized = true;
    }

    /** Main update called once per game frame. */
    public synchronized void update(float deltaSeconds) {
        if (!initialized || deltaSeconds <= 0.0f) {
            return;
        }

        float dt = Math.min(deltaSeconds, 0.25f);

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

        updateEngineTemperature(dt);
    }

    private void updateEngineTemperature(float dt) {
        if (state.isEngineRunning()) {
            float speedFactor = Math.abs(state.getSpeedKmh()) / 100.0f;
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

    // ROAD HAZARDS

    /** Safe to call repeatedly while approaching a hazard. */
    public RoadHazardSystem.HazardResponse evaluateHazard(
            RoadHazardSystem.Hazard hazard) {

        return RoadHazardSystem.evaluate(
            hazard,
            state.getSpeedKmh()
        );
    }

    /**
     * Call exactly once when the bus physically crosses
     * or hits the hazard, not every frame.
     */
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
