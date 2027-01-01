
package vehicle;

/**
 * Road hazard evaluation and impact handling.
 * evaluate() is safe to call repeatedly.
 * applyImpact() must be called once when the vehicle actually crosses
 * or hits the hazard.
 */
public final class RoadHazardSystem {

    public static final int TYPE_NONE = 0;
    public static final int TYPE_SPEED_BUMP = 1;
    public static final int TYPE_POTHOLE = 2;
    public static final int TYPE_ROADWORK = 3;
    public static final int TYPE_FLOOD = 4;

    private static final float SAFE_BUMP_SPEED_KMH = 20.0f;
    private static final float HIGH_RISK_BUMP_SPEED_KMH = 50.0f;

    private RoadHazardSystem() {
    }

    public static final class Hazard {
        public final int type;
        public final float distanceMetres;
        public final float severity;
        public final float heightMetres;

        public Hazard(
            int type,
            float distanceMetres,
            float severity,
            float heightMetres
        ) {
            this.type = type;
            this.distanceMetres = Math.max(0.0f, distanceMetres);
            this.severity = clamp(severity, 0.0f, 1.0f);
            this.heightMetres = Math.max(0.0f, heightMetres);
        }
    }

    public static final class HazardResponse {
        public final boolean warning;
        public final boolean immediateDanger;
        public final int hazardType;
        public final float recommendedSpeedKmh;
        public final String message;

        private HazardResponse(
            boolean warning,
            boolean immediateDanger,
            int hazardType,
            float recommendedSpeedKmh,
            String message
        ) {
            this.warning = warning;
            this.immediateDanger = immediateDanger;
            this.hazardType = hazardType;
            this.recommendedSpeedKmh = recommendedSpeedKmh;
            this.message = message;
        }
    }

    /**
     * Evaluates a hazard without applying damage.
     * Can safely be called every frame.
     */
    public static HazardResponse evaluate(
        Hazard hazard,
        float vehicleSpeedKmh
    ) {
        if (hazard == null || hazard.type == TYPE_NONE) {
            return response(
                false, false, TYPE_NONE, 100.0f, "Road clear."
            );
        }

        float speed = Math.abs(vehicleSpeedKmh);
        boolean warning = hazard.distanceMetres <= 80.0f;
        boolean danger = hazard.distanceMetres <= 15.0f;

        if (hazard.type == TYPE_SPEED_BUMP) {
            float recommended = SAFE_BUMP_SPEED_KMH;

            if (hazard.heightMetres >= 0.15f) {
                recommended = 10.0f;
            }

            boolean highRisk =
                speed >= HIGH_RISK_BUMP_SPEED_KMH
                && danger;

            return response(
                warning,
                highRisk,
                hazard.type,
                recommended,
                highRisk
                    ? "DANGER! Slow down immediately. Large speed bump ahead."
                    : "Speed bump ahead. Reduce speed for passenger comfort."
            );
        }

        if (hazard.type == TYPE_POTHOLE) {
            return response(
                warning,
                danger && speed > 35.0f,
                hazard.type,
                20.0f,
                "Pothole ahead. Reduce speed and avoid sudden steering."
            );
        }

        if (hazard.type == TYPE_ROADWORK) {
            return response(
                warning,
                danger,
                hazard.type,
                30.0f,
                "Roadworks ahead. Follow signs and proceed carefully."
            );
        }

        if (hazard.type == TYPE_FLOOD) {
            return response(
                warning,
                danger,
                hazard.type,
                10.0f,
                "Flooded road ahead. Assess water depth before proceeding."
            );
        }

        return response(
            warning,
            danger,
            hazard.type,
            20.0f,
            "Road hazard ahead. Drive carefully."
        );
    }

    /**
     * Applies physical damage once when an actual impact occurs.
     * Do not call this continuously from the frame update loop.
     */
    public static void applyImpact(
        YutongD14State vehicle,
        Hazard hazard,
        float speedKmh
    ) {
        if (vehicle == null || hazard == null) return;

        float speed = Math.abs(speedKmh);
        float severity = hazard.severity;

        if (hazard.type == TYPE_SPEED_BUMP) {
            if (speed <= SAFE_BUMP_SPEED_KMH) return;

            // Damage increases with speed and bump height.
            float speedFactor = clamp(
                (speed - SAFE_BUMP_SPEED_KMH) / 60.0f,
                0.0f,
                1.5f
            );

            float heightFactor = clamp(
                hazard.heightMetres / 0.20f,
                0.3f,
                1.5f
            );

            float damage = speedFactor * heightFactor
                * severity * 8.0f;

            vehicle.damageSuspension(damage);

            if (speed >= HIGH_RISK_BUMP_SPEED_KMH) {
                vehicle.damageTyres(damage * 0.35f);
            }

            return;
        }

        if (hazard.type == TYPE_POTHOLE) {
            float impact = clamp(speed / 50.0f, 0.0f, 1.5f)
                * severity;

            vehicle.damageSuspension(impact * 7.0f);
            vehicle.damageTyres(impact * 5.0f);
        }
    }

    private static HazardResponse response(
        boolean warning,
        boolean danger,
        int type,
        float recommendedSpeed,
        String message
    ) {
        return new HazardResponse(
            warning,
            danger,
            type,
            recommendedSpeed,
            message
        );
    }

    private static float clamp(
        float value,
        float min,
        float max
    ) {
        return Math.max(min, Math.min(max, value));
    }
}
