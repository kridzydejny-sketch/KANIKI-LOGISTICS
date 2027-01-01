
package vehicle;

/**
 * KANIKI LOGISTICS
 * GARAGE AND VEHICLE MAINTENANCE SYSTEM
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

    private float lastOilChangeKm;
    private float lastEngineServiceKm;
    private float lastBrakeInspectionKm;
    private float lastTyreInspectionKm;
    private float lastSuspensionInspectionKm;

    private float oilLife = 100f;

    private static final float OIL_INTERVAL = 10000f;
    private static final float ENGINE_INTERVAL = 30000f;
    private static final float BRAKE_INTERVAL = 10000f;
    private static final float TYRE_INTERVAL = 12000f;
    private static final float SUSPENSION_INTERVAL = 15000f;

    public VehicleMaintenanceSystem(YutongD14State state) {

        if (state == null) {
            throw new IllegalArgumentException(
                    "Vehicle state cannot be null");
        }

        this.state = state;

        float current = state.getOdometerKm();

        lastOilChangeKm = current;
        lastEngineServiceKm = current;
        lastBrakeInspectionKm = current;
        lastTyreInspectionKm = current;
        lastSuspensionInspectionKm = current;
    }

    public synchronized void update(
            float previousOdometer,
            float currentOdometer,
            float roadWearFactor) {

        if (Float.isNaN(currentOdometer)
                || Float.isInfinite(currentOdometer)
                || currentOdometer < 0f) {
            return;
        }

        float distance = currentOdometer - previousOdometer;

        if (distance <= 0f) return;

        float factor = clamp(roadWearFactor, 0.5f, 3f);

        state.damageEngine(distance * 0.00012f * factor);
        state.damageBrakes(distance * 0.00018f * factor);
        state.damageTyres(distance * 0.00022f * factor);
        state.damageSuspension(distance * 0.00016f * factor);

        oilLife = Math.max(
                0f,
                oilLife - distance * 100f / OIL_INTERVAL);
    }

    public synchronized ServiceStatus getServiceStatus(
            ServiceType type) {

        if (type == null) return ServiceStatus.NORMAL;

        float elapsed = getKilometresSinceService(type);
        float interval = getInterval(type);

        if (elapsed >= interval) {
            return ServiceStatus.OVERDUE;
        }

        if (elapsed >= interval * 0.85f) {
            return ServiceStatus.DUE_SOON;
        }

        return ServiceStatus.NORMAL;
    }

    /**
     * Performs the selected service and restores
     * the relevant vehicle component.
     */
    public synchronized boolean performService(ServiceType type) {

        if (type == null) return false;

        float current = state.getOdometerKm();

        switch (type) {

            case OIL_CHANGE:
                oilLife = 100f;
                lastOilChangeKm = current;
                return true;

            case ENGINE_SERVICE:
                state.repairEngine(100f);
                lastEngineServiceKm = current;
                return true;

            case BRAKE_INSPECTION:
                state.repairBrakes(100f);
                lastBrakeInspectionKm = current;
                return true;

            case TYRE_INSPECTION:
                state.repairTyres(100f);
                lastTyreInspectionKm = current;
                return true;

            case SUSPENSION_INSPECTION:
                state.repairSuspension(100f);
                lastSuspensionInspectionKm = current;
                return true;

            default:
                return false;
        }
    }

    /**
     * Records an inspection without repairing the component.
     */
    public synchronized boolean recordService(ServiceType type) {

        if (type == null) return false;

        float current = state.getOdometerKm();

        switch (type) {

            case OIL_CHANGE:
                lastOilChangeKm = current;
                oilLife = 100f;
                return true;

            case ENGINE_SERVICE:
                lastEngineServiceKm = current;
                return true;

            case BRAKE_INSPECTION:
                lastBrakeInspectionKm = current;
                return true;

            case TYRE_INSPECTION:
                lastTyreInspectionKm = current;
                return true;

            case SUSPENSION_INSPECTION:
                lastSuspensionInspectionKm = current;
                return true;

            default:
                return false;
        }
    }

    public synchronized float getOilLife() {
        return oilLife;
    }

    public synchronized float getKilometresSinceService(
            ServiceType type) {

        if (type == null) return 0f;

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
                return 0f;
        }
    }

    public synchronized float getKilometresUntilService(
            ServiceType type) {

        if (type == null) return 0f;

        return Math.max(
                0f,
                getInterval(type) -
                getKilometresSinceService(type));
    }

    public synchronized String getServiceMessage(
            ServiceType type) {

        if (type == null) return "UNKNOWN SERVICE";

        ServiceStatus status = getServiceStatus(type);

        if (status == ServiceStatus.OVERDUE) {
            return type.name() + " OVERDUE";
        }

        if (status == ServiceStatus.DUE_SOON) {
            return type.name() + " DUE SOON";
        }

        return type.name() + " NORMAL";
    }

    private float getInterval(ServiceType type) {

        switch (type) {

            case OIL_CHANGE:
                return OIL_INTERVAL;

            case ENGINE_SERVICE:
                return ENGINE_INTERVAL;

            case BRAKE_INSPECTION:
                return BRAKE_INTERVAL;

            case TYRE_INSPECTION:
                return TYRE_INTERVAL;

            case SUSPENSION_INSPECTION:
                return SUSPENSION_INTERVAL;

            default:
                return 0f;
        }
    }

    private static float clamp(
            float value, float min, float max) {

        return Math.max(min, Math.min(max, value));
    }
}
