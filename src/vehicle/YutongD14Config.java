
package vehicle;

/**
 * KANIKI LOGISTICS
 * YUTONG D14 CONFIGURATION
 *
 * Gameplay tuning values.
 * These are simulation defaults, not certified
 * manufacturer specifications.
 */
public final class YutongD14Config {

    private YutongD14Config() {
    }

    public static final String MODEL_NAME = "YUTONG D14";

    public static final float MAX_SPEED_KMH = 100.0f;
    public static final float REVERSE_MAX_SPEED_KMH = 18.0f;

    public static final float FUEL_CAPACITY_LITRES = 450.0f;
    public static final float INITIAL_FUEL_LITRES = 450.0f;

    public static final float VEHICLE_MASS_KG = 16500.0f;

    public static final float MAX_ENGINE_RPM = 2300.0f;
    public static final float IDLE_RPM = 600.0f;

    public static final float MAX_STEER_DEGREES = 28.0f;
    public static final float LOW_SPEED_STEER_KMH = 12.0f;

    public static final float SAFE_BUMP_SPEED_KMH = 15.0f;
    public static final float HIGH_RISK_BUMP_SPEED_KMH = 45.0f;
    public static final float MAX_BUMP_HEIGHT_METRES = 0.22f;

    public static final float COLLISION_DAMAGE_START_KMH = 12.0f;
    public static final float COLLISION_SEVERE_KMH = 55.0f;

    public static final float FUEL_LITRES_PER_HOUR_IDLE = 3.0f;
    public static final float FUEL_LITRES_PER_100KM_BASE = 32.0f;

    public static final float[] FORWARD_GEAR_RATIOS = {
        0.0f,
        4.70f,
        2.85f,
        1.90f,
        1.35f,
        1.00f,
        0.78f
    };

    public static final float REVERSE_GEAR_RATIO = 4.20f;

    public static float clamp(
            float value,
            float min,
            float max) {

        return Math.max(min, Math.min(max, value));
    }
}
