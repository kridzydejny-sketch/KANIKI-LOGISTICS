
package vehicle;

/**
 * KANIKI LOGISTICS
 * YUTONG D14 VEHICLE DYNAMICS
 *
 * Calculates gameplay motion effects for the vehicle body.
 * The ITsMagic physics adapter must apply these values
 * to the actual 3D vehicle and wheel transforms.
 */
public final class YutongD14VehicleDynamics {

    private float bodyRollDegrees;
    private float bodyPitchDegrees;
    private float verticalBounceMetres;
    private float suspensionCompression;
    private float vibration;

    private float steeringInput;
    private float brakingInput;

    private static final float MAX_BODY_ROLL = 7.0f;
    private static final float MAX_BODY_PITCH = 5.0f;
    private static final float MAX_BOUNCE = 0.18f;

    public synchronized void setDrivingInputs(
            float steering,
            float braking) {

        steeringInput = clamp(steering, -1.0f, 1.0f);
        brakingInput = clamp(braking, 0.0f, 1.0f);
    }

    /**
     * Called when the vehicle crosses a road bump.
     */
    public synchronized void applySpeedBump(
            float speedKmh,
            float bumpHeightMetres,
            float suspensionHealth) {

        float speedFactor = clamp(
                speedKmh / 60.0f,
                0.0f,
                1.5f
        );

        float heightFactor = clamp(
                bumpHeightMetres / 0.22f,
                0.0f,
                1.0f
        );

        float healthFactor = clamp(
                suspensionHealth / 100.0f,
                0.15f,
                1.0f
        );

        float impact = speedFactor
                * heightFactor
                / healthFactor;

        verticalBounceMetres = Math.min(
                MAX_BOUNCE,
                0.04f + impact * 0.10f
        );

        suspensionCompression = clamp(
                impact * 0.8f,
                0.0f,
                1.0f
        );

        vibration = Math.max(
                vibration,
                clamp(impact * 0.6f, 0.0f, 1.0f)
        );
    }

    /**
     * Update once per game frame.
     */
    public synchronized void update(
            float deltaSeconds,
            float speedKmh,
            float suspensionHealth) {

        if (deltaSeconds <= 0.0f || deltaSeconds > 0.25f) {
            return;
        }

        float speedFactor = clamp(
                speedKmh / 100.0f,
                0.0f,
                1.0f
        );

        float healthFactor = clamp(
                suspensionHealth / 100.0f,
                0.2f,
                1.0f
        );

        float targetRoll =
                -steeringInput
                * MAX_BODY_ROLL
                * speedFactor
                / healthFactor;

        float targetPitch =
                brakingInput
                * MAX_BODY_PITCH
                * speedFactor
                / healthFactor;

        bodyRollDegrees = smooth(
                bodyRollDegrees,
                targetRoll,
                deltaSeconds,
                4.0f
        );

        bodyPitchDegrees = smooth(
                bodyPitchDegrees,
                targetPitch,
                deltaSeconds,
                5.0f
        );

        verticalBounceMetres = smooth(
                verticalBounceMetres,
                0.0f,
                deltaSeconds,
                3.5f
        );

        suspensionCompression = smooth(
                suspensionCompression,
                0.0f,
                deltaSeconds,
                4.0f
        );

        vibration = smooth(
                vibration,
                0.0f,
                deltaSeconds,
                2.5f
        );
    }

    public synchronized float getBodyRollDegrees() {
        return bodyRollDegrees;
    }

    public synchronized float getBodyPitchDegrees() {
        return bodyPitchDegrees;
    }

    public synchronized float getVerticalBounceMetres() {
        return verticalBounceMetres;
    }

    public synchronized float getSuspensionCompression() {
        return suspensionCompression;
    }

    public synchronized float getVibration() {
        return vibration;
    }

    private static float smooth(
            float current,
            float target,
            float delta,
            float speed) {

        float factor = clamp(delta * speed, 0.0f, 1.0f);

        return current + (target - current) * factor;
    }

    private static float clamp(
            float value,
            float minimum,
            float maximum) {

        return Math.max(
                minimum,
                Math.min(maximum, value)
        );
    }
}
