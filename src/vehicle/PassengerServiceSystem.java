
package vehicle;

/**
 * KANIKI LOGISTICS
 * PASSENGER SERVICE SYSTEM
 *
 * Manages onboard meals, refreshments and premium services.
 * Java 8 compatible.
 *
 * Champagne is served to passengers only.
 * The driver never consumes alcohol while driving.
 */
public final class PassengerServiceSystem {

    public static final int SERVICE_NONE = 0;
    public static final int SERVICE_MEAL = 1;
    public static final int SERVICE_WATER = 2;
    public static final int SERVICE_SOFT_DRINK = 3;
    public static final int SERVICE_CHAMPAGNE = 4;
    public static final int SERVICE_REFRESHMENTS = 5;

    public static final int STATUS_IDLE = 0;
    public static final int STATUS_ANNOUNCED = 1;
    public static final int STATUS_IN_PROGRESS = 2;
    public static final int STATUS_COMPLETED = 3;
    public static final int STATUS_CANCELLED = 4;

    private int currentService;
    private int serviceStatus;

    private float serviceProgress;
    private float passengerSatisfaction;

    private boolean hostAvailable;
    private boolean driverComfortMode;

    private String hostAnnouncement;
    private String serviceMessage;

    private float originalSpeedKmh;

    private static final float COMFORT_SPEED_REDUCTION = 5.0f;
    private static final float MINIMUM_COMFORT_SPEED = 25.0f;

    public PassengerServiceSystem() {
        currentService = SERVICE_NONE;
        serviceStatus = STATUS_IDLE;

        serviceProgress = 0.0f;
        passengerSatisfaction = 75.0f;

        hostAvailable = true;
        driverComfortMode = false;

        hostAnnouncement = "";
        serviceMessage = "";

        originalSpeedKmh = 0.0f;
    }

    /** Host announces a new onboard service. */
    public synchronized boolean announceService(int serviceType) {

        if (!hostAvailable
                || serviceStatus == STATUS_IN_PROGRESS
                || serviceStatus == STATUS_ANNOUNCED
                || serviceType < SERVICE_MEAL
                || serviceType > SERVICE_REFRESHMENTS) {
            return false;
        }

        currentService = serviceType;
        serviceStatus = STATUS_ANNOUNCED;
        serviceProgress = 0.0f;

        driverComfortMode = false;
        originalSpeedKmh = 0.0f;

        hostAnnouncement = getAnnouncement(serviceType);
        serviceMessage = "Host has announced onboard service.";

        return true;
    }

    /**
     * Calculates a comfortable target speed.
     * Preserves the direction of travel.
     */
    public synchronized float activateComfortMode(
            float currentSpeedKmh) {

        if (serviceStatus != STATUS_ANNOUNCED
                && serviceStatus != STATUS_IN_PROGRESS) {
            return currentSpeedKmh;
        }

        if (!hostAvailable) {
            return currentSpeedKmh;
        }

        originalSpeedKmh = currentSpeedKmh;
        driverComfortMode = true;

        float absoluteSpeed = Math.abs(currentSpeedKmh);

        if (absoluteSpeed <= MINIMUM_COMFORT_SPEED) {
            return currentSpeedKmh;
        }

        float targetSpeed = Math.max(
                MINIMUM_COMFORT_SPEED,
                absoluteSpeed - COMFORT_SPEED_REDUCTION
        );

        return currentSpeedKmh < 0.0f
                ? -targetSpeed
                : targetSpeed;
    }

    /**
     * Applies the calculated comfort speed to the vehicle state.
     * The driving controller can later be used to make this
     * deceleration gradual instead of instantaneous.
     */
    public synchronized float activateComfortMode(
            YutongD14State vehicle) {

        if (vehicle == null || !vehicle.canDrive()) {
            return 0.0f;
        }

        float targetSpeed = activateComfortMode(
                vehicle.getSpeedKmh()
        );

        if (driverComfortMode) {
            vehicle.setSpeedKmh(targetSpeed);
        }

        return targetSpeed;
    }

    /** Host starts serving after the driver acknowledges. */
    public synchronized boolean startService() {

        if (serviceStatus != STATUS_ANNOUNCED
                || !hostAvailable) {
            return false;
        }

        serviceStatus = STATUS_IN_PROGRESS;
        serviceMessage = "Host is serving passengers.";

        return true;
    }

    /**
     * Updates service progress.
     * progressIncrement should be between 0 and 1.
     */
    public synchronized void updateService(
            float progressIncrement) {

        if (serviceStatus != STATUS_IN_PROGRESS
                || !hostAvailable
                || progressIncrement <= 0.0f) {
            return;
        }

        serviceProgress = Math.min(
                1.0f,
                serviceProgress + progressIncrement
        );

        if (serviceProgress >= 1.0f) {
            completeService();
        }
    }

    public synchronized void completeService() {

        if (serviceStatus != STATUS_IN_PROGRESS) {
            return;
        }

        serviceProgress = 1.0f;
        serviceStatus = STATUS_COMPLETED;

        passengerSatisfaction = Math.min(
                100.0f,
                passengerSatisfaction + 5.0f
        );

        serviceMessage = "Passenger service completed.";
        driverComfortMode = false;
    }

    public synchronized void cancelService(String reason) {

        if (serviceStatus == STATUS_IDLE
                || serviceStatus == STATUS_COMPLETED
                || serviceStatus == STATUS_CANCELLED) {
            return;
        }

        serviceStatus = STATUS_CANCELLED;
        driverComfortMode = false;

        serviceMessage = reason == null
                ? "Service cancelled."
                : reason;
    }

    public synchronized void resetService() {

        currentService = SERVICE_NONE;
        serviceStatus = STATUS_IDLE;

        serviceProgress = 0.0f;
        driverComfortMode = false;

        hostAnnouncement = "";
        serviceMessage = "";

        originalSpeedKmh = 0.0f;
    }

    public synchronized void setHostAvailable(boolean available) {

        hostAvailable = available;

        if (!available
                && (serviceStatus == STATUS_ANNOUNCED
                || serviceStatus == STATUS_IN_PROGRESS)) {
            cancelService("Host is unavailable.");
        }
    }

    public synchronized void setPassengerSatisfaction(float value) {
        passengerSatisfaction = Math.max(
                0.0f,
                Math.min(100.0f, value)
        );
    }

    public synchronized int getCurrentService() {
        return currentService;
    }

    public synchronized int getServiceStatus() {
        return serviceStatus;
    }

    public synchronized float getServiceProgress() {
        return serviceProgress;
    }

    public synchronized float getPassengerSatisfaction() {
        return passengerSatisfaction;
    }

    public synchronized boolean isHostAvailable() {
        return hostAvailable;
    }

    public synchronized boolean isDriverComfortModeActive() {
        return driverComfortMode;
    }

    public synchronized String getHostAnnouncement() {
        return hostAnnouncement;
    }

    public synchronized String getServiceMessage() {
        return serviceMessage;
    }

    public synchronized float getOriginalSpeedKmh() {
        return originalSpeedKmh;
    }

    private static String getAnnouncement(int service) {

        switch (service) {

            case SERVICE_MEAL:
                return "Ladies and gentlemen, it is time for meal service.";

            case SERVICE_WATER:
                return "Ladies and gentlemen, water is now available.";

            case SERVICE_SOFT_DRINK:
                return "Ladies and gentlemen, refreshments are available.";

            case SERVICE_CHAMPAGNE:
                return "Ladies and gentlemen, it is time for champagne service.";

            case SERVICE_REFRESHMENTS:
                return "Ladies and gentlemen, our refreshments service is beginning.";

            default:
                return "";
        }
    }
}
