
package vehicle;

/**
 * KANIKI LOGISTICS
 * ROAD HAZARD SYSTEM
 *
 * Handles speed bumps, potholes and road warnings.
 * Java 8 compatible.
 */
public final class RoadHazardSystem {

    public static final int TYPE_NONE = 0;
    public static final int TYPE_SPEED_BUMP = 1;
    public static final int TYPE_POTHOLE = 2;
    public static final int TYPE_ROADWORK = 3;
    public static final int TYPE_FLOOD = 4;

    public static final class Hazard {
        public final int type;
        public final float distanceMetres;
        public final float severity;
        public final float heightMetres;

        public Hazard(
                int type,
                float distanceMetres,
                float severity,
                float heightMetres) {

            this.type = type;
            this.distanceMetres = Math.max(0.0f, distanceMetres);
            this.severity = clamp01(severity);
            this.heightMetres = Math.max(0.0f, heightMetres);
        }
    }

    public static final class HazardResponse {
        public final boolean warningActive;
        public final boolean immediateDanger;
        public final String warningText;
        public final float recommendedSpeedKmh;
        public final int impactLevel;
        public final float suspensionDamage;
        public final float tyreDamage;

        private HazardResponse(
                boolean warning,
                boolean danger,
                String text,
                float recommendedSpeed,
                int level,
                float suspension,
                float tyres) {

            warningActive = warning;
            immediateDanger = danger;
            warningText = text;
            recommendedSpeedKmh = recommendedSpeed;
            impactLevel = level;
            suspensionDamage = suspension;
            tyreDamage = tyres;
        }
    }

    private RoadHazardSystem() {
    }

    public static HazardResponse evaluate(
            YutongD14State vehicle,
            Hazard hazard) {

        if (vehicle == null || hazard == null) {
            throw new IllegalArgumentException(
                    "Vehicle and hazard cannot be null");
        }

        float speed = vehicle.getSpeedKmh();
        float distance = hazard.distanceMetres;

        if (hazard.type == TYPE_NONE) {
            return safeResponse();
        }

        float warningDistance = 80.0f;

        if (speed > 70.0f) {
            warningDistance = 120.0f;
        }

        boolean warning = distance <= warningDistance;
        boolean danger = distance <= 15.0f;

        float recommendedSpeed = 40.0f;
        String message = "ROAD HAZARD AHEAD";

        if (hazard.type == TYPE_SPEED_BUMP) {
            recommendedSpeed = 15.0f;
            message = "SPEED BUMP AHEAD";
        } else if (hazard.type == TYPE_POTHOLE) {
            recommendedSpeed = 20.0f;
            message = "POTHOLE AHEAD";
        } else if (hazard.type == TYPE_ROADWORK) {
            recommendedSpeed = 25.0f;
            message = "ROAD WORK AHEAD";
        } else if (hazard.type == TYPE_FLOOD) {
            recommendedSpeed = 10.0f;
            message = "FLOODED ROAD AHEAD";
        }

        float suspensionDamage = 0.0f;
        float tyreDamage = 0.0f;
        int impactLevel = VehicleDamageModel.IMPACT_NONE;

        if (danger && hazard.type == TYPE_SPEED_BUMP) {

            VehicleDamageModel.DamageReport report =
                    VehicleDamageModel.applySpeedBump(
                            vehicle,
                            speed,
                            hazard.heightMetres
                    );

            suspensionDamage = report.suspensionDamage;
            tyreDamage = report.tyreDamage;
            impactLevel = report.impactLevel;

        } else if (danger && hazard.type == TYPE_POTHOLE) {

            float severity = hazard.severity
                    * Math.max(0.0f, speed - 10.0f)
                    * 0.025f;

            suspensionDamage = severity * 0.7f;
            tyreDamage = severity;

            vehicle.damageSuspension(suspensionDamage);
            vehicle.damageTyres(tyreDamage);

            if (speed >= 45.0f) {
                impactLevel =
                        VehicleDamageModel.IMPACT_SEVERE;
            } else if (speed >= 25.0f) {
                impactLevel =
                        VehicleDamageModel.IMPACT_MODERATE;
            } else {
                impactLevel =
                        VehicleDamageModel.IMPACT_MINOR;
            }
        }

        return new HazardResponse(
                warning,
                danger,
                warning ? message : "",
                recommendedSpeed,
                impactLevel,
                suspensionDamage,
                tyreDamage
        );
    }

    private static HazardResponse safeResponse() {
        return new HazardResponse(
                false,
                false,
                "",
                YutongD14Config.MAX_SPEED_KMH,
                VehicleDamageModel.IMPACT_NONE,
                0.0f,
                0.0f
        );
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
