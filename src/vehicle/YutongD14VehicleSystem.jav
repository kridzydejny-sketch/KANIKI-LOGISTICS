
package vehicle;

/**
 * Main coordination layer for the Yutong D14.
 *
 * Connects the vehicle state, driving controller,
 * lighting customization and passenger service systems.
 *
 * This is the game-logic layer. ITsMagic rendering,
 * physics and input adapters will connect to it later.
 */
public final class YutongD14VehicleSystem {

    private final YutongD14State state;
    private final YutongD14DrivingController drivingController;
    private final BusLightingCustomization lighting;
    private final PassengerServiceSystem passengerService;

    private boolean initialized;

    public YutongD14VehicleSystem() {
        state = new YutongD14State();
        drivingController = new YutongD14DrivingController(state);
        lighting = new BusLightingCustomization();
        passengerService = new PassengerServiceSystem();

        initialized = true;
    }

    /**
     * Update the vehicle driving simulation.
     * Call once per game frame from the engine adapter.
     */
    public void update(float deltaSeconds) {
        if (!initialized || deltaSeconds <= 0.0f) {
            return;
        }

        drivingController.update(deltaSeconds);
    }

    public boolean isInitialized() {
        return initialized;
    }

    public YutongD14State getState() {
        return state;
    }

    public YutongD14DrivingController getDrivingController() {
        return drivingController;
    }

    public BusLightingCustomization getLighting() {
        return lighting;
    }

    public PassengerServiceSystem getPassengerService() {
        return passengerService;
    }

    /**
     * Start the engine through the driving controller.
     */
    public void startEngine() {
        drivingController.startEngine();
    }

    /**
     * Stop the engine through the driving controller.
     */
    public void stopEngine() {
        drivingController.stopEngine();
    }

    /**
     * Forward accelerator input.
     */
    public void setAccelerator(float value) {
        drivingController.setAccelerator(value);
    }

    /**
     * Forward brake input.
     */
    public void setBrake(float value) {
        drivingController.setBrake(value);
    }

    /**
     * Forward steering input.
     */
    public void setSteering(float value) {
        drivingController.setSteering(value);
    }

    /**
     * Forward handbrake input.
     */
    public void setHandbrake(boolean active) {
        drivingController.setHandbrake(active);
    }

    /**
     * Select transmission gear.
     */
    public void selectGear(int gear) {
        drivingController.selectGear(gear);
    }

    /**
     * Update onboard passenger service progress.
     * Progress increment must be between 0 and 1.
     */
    public void updatePassengerService(float progressIncrement) {
        passengerService.updateService(progressIncrement);
    }

    /**
     * Return a dashboard snapshot.
     */
    public YutongD14Dashboard getDashboardSnapshot(
            float engineTemperatureC) {
        return YutongD14Dashboard.capture(
                state,
                engineTemperatureC
        );
    }

    /**
     * Reset trip distance without resetting vehicle condition.
     */
    public void resetTrip() {
        state.resetTrip();
    }
}
