
package vehicle;

/**
 * KANIKI LOGISTICS
 * VEHICLE MAINTENANCE AND WEAR SYSTEM
 * Java 8 compatible.
 */
public final class VehicleMaintenanceSystem {

    public enum ServiceType {
        OIL_CHANGE,
        ENGINE_SERVICE,
        BRAKE_INSPECTION,
        TYRE_INSPECTION,
        SUSPENSION_INSPECTION
    }

    public enum ServiceStatus {
        NORMAL,
        DUE_SOON,
        OVERDUE
    }

    private final YutongD14State state;

    private float lastOdometer;
    private float lastOilChangeKm;
    private float lastEngineServiceKm;
    private float lastBrakeInspectionKm;
    private float lastTyreInspectionKm;
    private float lastSuspensionInspectionKm;

    private float oilLife = 100.0f;

    private static final float OIL_INTERVAL = 10000.0f;
    private static final float ENGINE_INTERVAL = 30000.0f;
    private static final float BRAKE_INTERVAL = 10000.0f;
    private static final float TYRE_INTERVAL = 12000.0f;
    private static final float SUSPENSION_INTERVAL = 15000.0f;

    public VehicleMaintenanceSystem(YutongD14State state) {
        if (state == null) {
            throw new IllegalArgumentException(
                    "Vehicle state cannot be null");
        }

        this.state = state;

        lastOdometer = state.getOdometerKm();
        lastOilChangeKm = lastOdometer;
        lastEngineServiceKm = lastOdometer;
        lastBrakeInspectionKm = lastOdometer;
        lastTyreInspectionKm = lastOdometer;
        lastSuspensionInspectionKm = lastOdometer;
    }

    /**
     * Call once per vehicle update.
     */
    public synchronized void update(
            float previousOdometer,
            float currentOdometer,
            float roadWearFactor) {

        if (Float.isNaN(currentOdometer)
                || Float.isInfinite(currentOdometer)
                || currentOdometer < 0.0f) {
            return;
        }

        float distance = currentOdometer - previousOdometer;

        if (distance <= 0.0f) {
            lastOdometer = currentOdometer;
            return;
        }

        float roadFactor = clamp(
                roadWearFactor, 0.5f, 3.0f);

        // Gradual component wear per kilometre.
        state.damageEngine(distance * 0.00012f * roadFactor);
        state.damageBrakes(distance * 0.00018f * roadFactor);
        state.damageTyres(distance * 0.00022f * roadFactor);
        state.damageSuspension(distance * 0.00016f * roadFactor);

        // Oil life decreases with mileage.
        oilLife = Math.max(
                0.0f,
                oilLife - distance * 100.0f / OIL_INTERVAL
        );

        lastOdometer = currentOdometer;
    }

    public synchronized ServiceStatus getServiceStatus(
            ServiceType type) {

        if (type == null) return ServiceStatus.NORMAL;

        float current = state.getOdometerKm();
        float elapsed;
        float interval;

        switch (type) {
            case OIL_CHANGE:
                elapsed = current - lastOilChangeKm;
                interval = OIL_INTERVAL;
                break;

            case ENGINE_SERVICE:
                elapsed = current - lastEngineServiceKm;
                interval = ENGINE_INTERVAL;
                break;

            case BRAKE_INSPECTION:
                elapsed = current - lastBrakeInspectionKm;
                interval = BRAKE_INTERVAL;
                break;

            case TYRE_INSPECTION:
                elapsed = current - lastTyreInspectionKm;
                interval = TYRE_INTERVAL;
                break;

            case SUSPENSION_INSPECTION:
                elapsed = current - lastSuspensionInspectionKm;
                interval = SUSPENSION_INTERVAL;
                break;

            default:
                return ServiceStatus.NORMAL;
        }

        if (elapsed >= interval) {
            return ServiceStatus.OVERDUE;
        }

        if (elapsed >= interval * 0.85f) {
            return ServiceStatus.DUE_SOON;
        }

        return ServiceStatus.NORMAL;
    }

    public synchronized boolean recordService(ServiceType type) {
        if (type == null) return false;

        float current = state.getOdometerKm();

        switch (type) {
            case OIL_CHANGE:
                lastOilChangeKm = current;
                oilLife = 100.0f;
                break;

            case ENGINE_SERVICE:
                lastEngineServiceKm = current;
                break;

            case BRAKE_INSPECTION:
                lastBrakeInspectionKm = current;
                break;

            case TYRE_INSPECTION:
                lastTyreInspectionKm = current;
                break;

            case SUSPENSION_INSPECTION:
                lastSuspensionInspectionKm = current;
                break;

            default:
                return false;
        }

        return true;
    }

    public synchronized float getOilLife() {
        return oilLife;
    }

    public synchronized float getKilometresSinceService(
            ServiceType type) {

        if (type == null) return 0.0f;

        float current = state.getOdometerKm();

        switch (type) {
            case OIL_CHANGE:
                return current - lastOilChangeKm;

            case ENGINE_SERVICE:
                return current - lastEngineServiceKm;

            case BRAKE_INSPECTION:
                return current - lastBrakeInspectionKm;

            case TYRE_INSPECTION:
                return current - lastTyreInspectionKm;

            case SUSPENSION_INSPECTION:
                return current - lastSuspensionInspectionKm;

            default:
                return 0.0f;
        }
    }

    public synchronized float getKilometresUntilService(
            ServiceType type) {

        if (type == null) return 0.0f;

        float interval;

        switch (type) {
            case OIL_CHANGE:
                interval = OIL_INTERVAL;
                break;
            case ENGINE_SERVICE:
                interval = ENGINE_INTERVAL;
                break;
            case BRAKE_INSPECTION:
                interval = BRAKE_INTERVAL;
                break;
            case TYRE_INSPECTION:
                interval = TYRE_INTERVAL;
                break;
            case SUSPENSION_INSPECTION:
                interval = SUSPENSION_INTERVAL;
                break;
            default:
                return 0.0f;
        }

        return Math.max(
                0.0f,
                interval - getKilometresSinceService(type));
    }

    public synchronized String getServiceMessage(
            ServiceType type) {

        ServiceStatus status = getServiceStatus(type);

        if (status == ServiceStatus.OVERDUE) {
            return type.name() + " OVERDUE";
        }

        if (status == ServiceStatus.DUE_SOON) {
            return type.name() + " DUE SOON";
        }

        return type.name() + " NORMAL";
    }

    private static float clamp(
            float value, float min, float max) {

        return Math.max(min, Math.min(max, value));
    }
}
