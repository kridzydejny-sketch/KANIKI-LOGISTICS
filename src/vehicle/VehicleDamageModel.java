
package vehicle;

/**
 * KANIKI LOGISTICS
 * VEHICLE DAMAGE MODEL
 *
 * Calculates collision, tyre, brake and suspension damage.
 * Java 8 compatible.
 */
public final class VehicleDamageModel {

    private VehicleDamageModel() {
    }

    public static final int IMPACT_NONE = 0;
    public static final int IMPACT_MINOR = 1;
    public static final int IMPACT_MODERATE = 2;
    public static final int IMPACT_SEVERE = 3;
    public static final int IMPACT_CRITICAL = 4;

    public static final class DamageReport {
        public final int impactLevel;
        public final float impactSpeedKmh;
        public final float engineDamage;
        public final float brakeDamage;
        public final float tyreDamage;
        public final float suspensionDamage;

        private DamageReport(
                int level,
                float speed,
                float engine,
                float brakes,
                float tyres,
                float suspension) {

            impactLevel = level;
            impactSpeedKmh = speed;
            engineDamage = engine;
            brakeDamage = brakes;
            tyreDamage = tyres;
            suspensionDamage = suspension;
        }

        public boolean hasDamage() {
            return engineDamage > 0.0f
                    || brakeDamage > 0.0f
                    || tyreDamage > 0.0f
                    || suspensionDamage > 0.0f;
        }
    }

    /**
     * Simulates a collision using impact speed.
     * Severity is a gameplay approximation, not real crash testing.
     */
    public static DamageReport applyCollision(
            YutongD14State state,
            float impactSpeedKmh,
            float impactAngleFactor) {

        if (state == null) {
            throw new IllegalArgumentException(
                    "Vehicle state cannot be null");
        }

        float speed = Math.max(0.0f, impactSpeedKmh);

        float angle = YutongD14Config.clamp(
                impactAngleFactor,
                0.0f,
                1.0f
        );

        if (speed < 12.0f || angle <= 0.0f) {
            return new DamageReport(
                    IMPACT_NONE, speed, 0, 0, 0, 0);
        }

        float severity = speed * speed / 1000.0f;
        severity *= angle;

        float engineDamage = severity * 0.12f;
        float brakeDamage = severity * 0.08f;
        float tyreDamage = severity * 0.10f;
        float suspensionDamage = severity * 0.16f;

        engineDamage = Math.min(45.0f, engineDamage);
        brakeDamage = Math.min(35.0f, brakeDamage);
        tyreDamage = Math.min(40.0f, tyreDamage);
        suspensionDamage = Math.min(50.0f, suspensionDamage);

        state.damageEngine(engineDamage);
        state.damageBrakes(brakeDamage);
        state.damageTyres(tyreDamage);
        state.damageSuspension(suspensionDamage);

        int level;

        if (speed >= 75.0f) {
            level = IMPACT_CRITICAL;
        } else if (speed >= 55.0f) {
            level = IMPACT_SEVERE;
        } else if (speed >= 35.0f) {
            level = IMPACT_MODERATE;
        } else {
            level = IMPACT_MINOR;
        }

        return new DamageReport(
                level,
                speed,
                engineDamage,
                brakeDamage,
                tyreDamage,
                suspensionDamage
        );
    }

    /**
     * Simulates damage from driving over a speed bump.
     */
    public static DamageReport applySpeedBump(
            YutongD14State state,
            float speedKmh,
            float bumpHeightMetres) {

        if (state == null) {
            throw new IllegalArgumentException(
                    "Vehicle state cannot be null");
        }

        float speed = Math.max(0.0f, speedKmh);

        float height = YutongD14Config.clamp(
                bumpHeightMetres,
                0.0f,
                YutongD14Config.MAX_BUMP_HEIGHT_METRES
        );

        if (height <= 0.0f || speed <= 15.0f) {
            return new DamageReport(
                    IMPACT_NONE, speed, 0, 0, 0, 0);
        }

        float excessSpeed = speed - 15.0f;
        float severity = excessSpeed * height * 0.20f;

        float suspensionDamage = severity * 0.70f;
        float tyreDamage = severity * 0.20f;
        float brakeDamage = severity * 0.05f;

        state.damageSuspension(suspensionDamage);
        state.damageTyres(tyreDamage);
        state.damageBrakes(brakeDamage);

        int level = speed >= 50.0f
                ? IMPACT_SEVERE
                : speed >= 30.0f
                    ? IMPACT_MODERATE
                    : IMPACT_MINOR;

        return new DamageReport(
                level,
                speed,
                0.0f,
                brakeDamage,
                tyreDamage,
                suspensionDamage
        );
    }

    public static String getImpactLabel(int level) {
        switch (level) {
            case IMPACT_MINOR:
                return "MINOR IMPACT";
            case IMPACT_MODERATE:
                return "MODERATE IMPACT";
            case IMPACT_SEVERE:
                return "SEVERE IMPACT";
            case IMPACT_CRITICAL:
                return "CRITICAL IMPACT";
            default:
                return "NO IMPACT";
        }
    }
}
